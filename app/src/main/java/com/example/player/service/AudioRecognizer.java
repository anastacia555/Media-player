package com.example.player.service;

import android.content.Context;
import android.util.Log;
import com.acrcloud.rec.ACRCloudClient;
import com.acrcloud.rec.ACRCloudConfig;
import com.acrcloud.rec.ACRCloudResult;
import com.acrcloud.rec.IACRCloudListener;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Encapsula a lógica para o reconhecimento de áudio usando o SDK da ACRCloud.
 */
public class AudioRecognizer {

    private static final String TAG = "AudioRecognizer";

    private final ACRCloudClient mClient;
    private boolean mProcessing = false;
    private final RecognitionListener listener;

    public interface RecognitionListener {
        void onResult(String title, String artist);
        void onError(String message);
    }

    public AudioRecognizer(Context context, RecognitionListener listener) {
        this.listener = listener;

        ACRCloudConfig mConfig = new ACRCloudConfig();
        mConfig.acrcloudListener = new IACRCloudListener() {
            @Override
            public void onResult(ACRCloudResult acrResult) {
                mProcessing = false;
                String result = acrResult.getResult();
                Log.d(TAG, "Raw Result: " + result);
                parseResult(result);
            }

            @Override
            public void onVolumeChanged(double volume) {
                // Não é necessário implementar.
            }
        };

        // =========================================================================
        // ATENÇÃO: Coloque aqui as SUAS credenciais da ACRCloud.
        mConfig.host = "identify-eu-west-1.acrcloud.com"; // Ex: identify-eu-west-1.acrcloud.com
        mConfig.accessKey = "00b2c680deeb30f98e05d0a984f329b4\n";
        mConfig.accessSecret = "UPmzBRWTUEOuHtA07lAuLHb3HlbCTX7pYYCMw41F";
        // =========================================================================

        mConfig.context = context;
        mConfig.recMode = ACRCloudConfig.ACRCloudRecMode.REC_MODE_REMOTE;

        mClient = new ACRCloudClient();
        boolean success = mClient.initWithConfig(mConfig);
        if (!success) {
            Log.e(TAG, "Failed to initialize ACRCloud Client");
            if (this.listener != null) {
                this.listener.onError("Falha na inicialização do serviço.");
            }
        }
    }

    private void parseResult(String result) {
        try {
            if (result == null) {
                if (listener != null) listener.onError("Resultado nulo recebido.");
                return;
            }
            JSONObject json = new JSONObject(result);
            JSONObject status = json.getJSONObject("status");
            int code = status.getInt("code");

            if (code == 0) { // Sucesso
                JSONObject metadata = json.getJSONObject("metadata");
                if (metadata.has("music")) {
                    JSONArray music = metadata.getJSONArray("music");
                    if (music.length() > 0) {
                        JSONObject song = music.getJSONObject(0);
                        String title = song.getString("title");
                        String artistName = "Artista Desconhecido";
                        if (song.has("artists")) {
                            artistName = song.getJSONArray("artists").getJSONObject(0).getString("name");
                        }
                        if (listener != null) {
                            listener.onResult(title, artistName);
                        }
                        return;
                    }
                }
            }

            // Se chegou aqui, o reconhecimento falhou.
            if (listener != null) {
                String msg = status.has("msg") ? status.getString("msg") : "Nenhuma música reconhecida.";
                listener.onError(msg);
                Log.e(TAG, "ACRCloud Error: code=" + code + ", msg=" + msg);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing JSON: " + e.getMessage());
            if (listener != null) {
                listener.onError("Erro ao processar o resultado.");
            }
        }
    }

    public void startRecognition() {
        if (mClient == null) {
            if (listener != null) listener.onError("Cliente não inicializado.");
            return;
        }
        if (mProcessing) return;
        mProcessing = true;
        mClient.startRecognize();
    }

    public void stopRecognition() {
        if (mClient != null && mProcessing) {
            mClient.cancel();
        }
        mProcessing = false;
    }

    public void release() {
        if (mClient != null) {
            mClient.release();
        }
    }

    // ================== MÉTODO ADICIONADO AQUI ==================
    /**
     * Verifica se o reconhecimento está atualmente em andamento.
     * @return `true` se estiver processando, `false` caso contrário.
     */
    public boolean isProcessing() {
        return mProcessing;
    }
    // ==========================================================
}
