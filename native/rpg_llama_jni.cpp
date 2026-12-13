// Ponte JNI mínima entre o jogo e o llama.cpp.
// Toda a lógica de jogo fica em Kotlin; aqui só carregamos o modelo e geramos texto.
#include <jni.h>
#include <string>
#include <vector>
#include <atomic>
#include <cstring>
#include "llama.h"

#ifdef __ANDROID__
#include <android/log.h>
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "rpgllama", __VA_ARGS__)
#else
#include <cstdio>
#define LOGI(...) do { fprintf(stderr, __VA_ARGS__); fprintf(stderr, "\n"); } while (0)
#endif

struct RpgLlama {
    llama_model * model = nullptr;
    llama_context * ctx = nullptr;
    const llama_vocab * vocab = nullptr;
    int n_ctx = 0;
    std::vector<llama_token> cache; // tokens já presentes no cache KV (prompt + resposta anteriores)
};

static std::atomic<bool> g_backend_ready{false};

static void quiet_log(enum ggml_log_level level, const char * text, void *) {
    if (level >= GGML_LOG_LEVEL_WARN) { LOGI("%s", text); }
}

static jbyteArray to_bytes(JNIEnv * env, const std::string & s) {
    jbyteArray arr = env->NewByteArray((jsize) s.size());
    env->SetByteArrayRegion(arr, 0, (jsize) s.size(), reinterpret_cast<const jbyte *>(s.data()));
    return arr;
}

static std::string from_bytes(JNIEnv * env, jbyteArray arr) {
    if (!arr) return {};
    jsize n = env->GetArrayLength(arr);
    std::string s((size_t) n, '\0');
    env->GetByteArrayRegion(arr, 0, n, reinterpret_cast<jbyte *>(&s[0]));
    return s;
}

// Quantos bytes do início de `s` formam UTF-8 completo (evita cortar um caractere no meio).
static size_t valid_utf8_prefix(const std::string & s) {
    size_t i = 0, last_ok = 0;
    while (i < s.size()) {
        unsigned char c = (unsigned char) s[i];
        size_t len = c < 0x80 ? 1 : (c >> 5) == 0x6 ? 2 : (c >> 4) == 0xE ? 3 : (c >> 3) == 0x1E ? 4 : 1;
        if (i + len > s.size()) break;
        i += len;
        last_ok = i;
    }
    return last_ok;
}

extern "C" JNIEXPORT jlong JNICALL
Java_cronicas_ai_LlamaNative_nativeLoad(JNIEnv * env, jobject, jstring jpath, jint n_threads, jint n_ctx) {
    if (!g_backend_ready.exchange(true)) {
        llama_log_set(quiet_log, nullptr);
        llama_backend_init();
    }
    const char * path = env->GetStringUTFChars(jpath, nullptr);
    llama_model_params mp = llama_model_default_params();
    mp.n_gpu_layers = 0;
    llama_model * model = llama_model_load_from_file(path, mp);
    env->ReleaseStringUTFChars(jpath, path);
    if (!model) { LOGI("falha ao carregar modelo"); return 0; }

    llama_context_params cp = llama_context_default_params();
    cp.n_ctx = (uint32_t) n_ctx;
    cp.n_batch = 512;
    cp.n_ubatch = 512;
    cp.n_threads = n_threads;
    cp.n_threads_batch = n_threads;
    llama_context * ctx = llama_init_from_model(model, cp);
    if (!ctx) { llama_model_free(model); LOGI("falha ao criar contexto"); return 0; }

    auto * h = new RpgLlama();
    h->model = model;
    h->ctx = ctx;
    h->vocab = llama_model_get_vocab(model);
    h->n_ctx = (int) llama_n_ctx(ctx);
    return reinterpret_cast<jlong>(h);
}

extern "C" JNIEXPORT void JNICALL
Java_cronicas_ai_LlamaNative_nativeFree(JNIEnv *, jobject, jlong handle) {
    auto * h = reinterpret_cast<RpgLlama *>(handle);
    if (!h) return;
    if (h->ctx) llama_free(h->ctx);
    if (h->model) llama_model_free(h->model);
    delete h;
}

extern "C" JNIEXPORT jint JNICALL
Java_cronicas_ai_LlamaNative_nativeContextSize(JNIEnv *, jobject, jlong handle) {
    auto * h = reinterpret_cast<RpgLlama *>(handle);
    return h ? h->n_ctx : 0;
}

extern "C" JNIEXPORT jint JNICALL
Java_cronicas_ai_LlamaNative_nativeCountTokens(JNIEnv * env, jobject, jlong handle, jbyteArray jtext) {
    auto * h = reinterpret_cast<RpgLlama *>(handle);
    if (!h) return -1;
    std::string text = from_bytes(env, jtext);
    int n = -llama_tokenize(h->vocab, text.c_str(), (int32_t) text.size(), nullptr, 0, true, true);
    return n;
}

// Gera uma resposta para (system, user). `grammar` (GBNF) pode ser vazio.
// `callback.onBytes(byte[])` recebe pedaços do texto; se retornar false, a geração é interrompida.
extern "C" JNIEXPORT jbyteArray JNICALL
Java_cronicas_ai_LlamaNative_nativeGenerate(JNIEnv * env, jobject, jlong handle,
                                            jbyteArray jsystem, jbyteArray juser, jbyteArray jgrammar,
                                            jint max_tokens, jfloat temperature, jint seed, jobject callback) {
    auto * h = reinterpret_cast<RpgLlama *>(handle);
    if (!h) return nullptr;
    std::string sys = from_bytes(env, jsystem);
    std::string user = from_bytes(env, juser);
    std::string grammar = from_bytes(env, jgrammar);

    // 1. Monta o prompt com o template de chat do próprio modelo.
    llama_chat_message msgs[2] = { {"system", sys.c_str()}, {"user", user.c_str()} };
    const char * tmpl = llama_model_chat_template(h->model, nullptr);
    std::vector<char> buf(sys.size() * 2 + user.size() * 2 + 1024);
    int32_t len = llama_chat_apply_template(tmpl, msgs, 2, true, buf.data(), (int32_t) buf.size());
    if (len > (int32_t) buf.size()) {
        buf.resize((size_t) len + 1);
        len = llama_chat_apply_template(tmpl, msgs, 2, true, buf.data(), (int32_t) buf.size());
    }
    if (len < 0) { LOGI("template de chat indisponível"); return nullptr; }
    std::string prompt(buf.data(), (size_t) len);

    // 2. Tokeniza.
    int n_prompt = -llama_tokenize(h->vocab, prompt.c_str(), (int32_t) prompt.size(), nullptr, 0, true, true);
    std::vector<llama_token> tokens((size_t) n_prompt);
    if (llama_tokenize(h->vocab, prompt.c_str(), (int32_t) prompt.size(), tokens.data(), n_prompt, true, true) < 0) {
        return nullptr;
    }
    if (n_prompt + max_tokens > h->n_ctx) {
        LOGI("prompt grande demais: %d tokens", n_prompt);
        return nullptr;
    }

    // 3. Reaproveita o prefixo em comum com a chamada anterior (o prompt de sistema e o contexto estável).
    llama_memory_t mem = llama_get_memory(h->ctx);
    size_t keep = 0;
    while (keep < h->cache.size() && keep < tokens.size() && h->cache[keep] == tokens[keep]) keep++;
    if (keep >= tokens.size()) keep = tokens.size() - 1; // precisa decodificar ao menos 1 token para obter logits
    if (keep == 0 || !llama_memory_seq_rm(mem, 0, (llama_pos) keep, -1)) {
        llama_memory_clear(mem, true);
        keep = 0;
    }
    h->cache.assign(tokens.begin(), tokens.begin() + keep);
    for (size_t i = keep; i < tokens.size(); i += 512) {
        int n = (int) std::min<size_t>(512, tokens.size() - i);
        llama_batch batch = llama_batch_get_one(tokens.data() + i, n);
        if (llama_decode(h->ctx, batch) != 0) { LOGI("falha no decode do prompt"); h->cache.clear(); llama_memory_clear(mem, true); return nullptr; }
        h->cache.insert(h->cache.end(), tokens.begin() + i, tokens.begin() + i + n);
    }

    // 4. Amostragem.
    llama_sampler * smpl = llama_sampler_chain_init(llama_sampler_chain_default_params());
    if (!grammar.empty()) {
        llama_sampler * g = llama_sampler_init_grammar(h->vocab, grammar.c_str(), "root");
        if (!g) { llama_sampler_free(smpl); LOGI("gramática inválida"); return nullptr; }
        llama_sampler_chain_add(smpl, g);
    }
    llama_sampler_chain_add(smpl, llama_sampler_init_penalties(llama_vocab_n_tokens(h->vocab), 64, 1.15f, 0.0f, 0.0f));
    llama_sampler_chain_add(smpl, llama_sampler_init_top_k(40));
    llama_sampler_chain_add(smpl, llama_sampler_init_top_p(0.9f, 1));
    llama_sampler_chain_add(smpl, llama_sampler_init_temp(temperature));
    llama_sampler_chain_add(smpl, llama_sampler_init_dist((uint32_t) seed));

    jmethodID onBytes = nullptr;
    if (callback) {
        jclass cls = env->GetObjectClass(callback);
        onBytes = env->GetMethodID(cls, "onBytes", "([B)Z");
    }

    std::string out, pending;
    char piece[256];
    for (int i = 0; i < max_tokens; i++) {
        llama_token tok = llama_sampler_sample(smpl, h->ctx, -1);
        if (llama_vocab_is_eog(h->vocab, tok)) break;
        int n = llama_token_to_piece(h->vocab, tok, piece, sizeof(piece), 0, false);
        if (n > 0) {
            pending.append(piece, (size_t) n);
            size_t ok = valid_utf8_prefix(pending);
            if (ok > 0) {
                std::string chunk = pending.substr(0, ok);
                pending.erase(0, ok);
                out += chunk;
                if (onBytes) {
                    jbyteArray arr = to_bytes(env, chunk);
                    jboolean cont = env->CallBooleanMethod(callback, onBytes, arr);
                    env->DeleteLocalRef(arr);
                    if (env->ExceptionCheck() || !cont) break;
                }
            }
        }
        llama_batch batch = llama_batch_get_one(&tok, 1);
        if (llama_decode(h->ctx, batch) != 0) break;
        h->cache.push_back(tok);
    }
    out += pending;
    llama_sampler_free(smpl);
    return to_bytes(env, out);
}
