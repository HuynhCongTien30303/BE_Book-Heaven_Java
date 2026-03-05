package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class VietQrService {

    private final OkHttpClient okHttpClient = new OkHttpClient();

    public String generateVietQrCode(
            String accountNumber,
            String accountName,
            String bankBin,
            Long amount,
            String content
    ) {
        try {
            String url = "https://api.vietqr.io/v2/generate";

            VietQRRequest requestObj = new VietQRRequest();
            requestObj.setAccountNo(accountNumber);
            requestObj.setAccountName(accountName);
            requestObj.setAcqId(bankBin);
            requestObj.setAddInfo("");
            requestObj.setAmount(amount.toString());
            requestObj.setTemplate("compact");

            // Serialize request to JSON
            Gson gson = new Gson();
            String json = gson.toJson(requestObj);

            RequestBody body = RequestBody.create(
                    json,
                    okhttp3.MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("User-Agent", "SpringBoot-OkHttp") // Some APIs require UA
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("VietQR API error: HTTP {}", response.code());
                    return "";
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                JsonObject data = jsonResponse.getAsJsonObject("data");
                return data.get("qrDataURL").getAsString();
            }

        } catch (Exception e) {
            log.error("Generate viet QR code error", e);
            return "";
        }
    }

    @Data
    public static class VietQRRequest {
        private String accountNo;
        private String accountName;
        private String acqId;
        private String addInfo;
        private String amount;
        private String template;
    }
}
