package app.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * openBD API から ISBN をキーに書誌情報を取得するクライアント。
 *
 * エンドポイント: https://api.openbd.jp/v1/get?isbn=ISBN
 * レスポンスは配列で、要素が null なら該当書籍なし。
 * 書名・著者は 要素.summary.title / 要素.summary.author に入る。
 */
public class BookApiClient {

    /** APIから取得した書誌情報を表す軽量な戻り値。 */
    public record BookInfo(String isbn, String title, String author) {}

    private static final String ENDPOINT = "https://api.openbd.jp/v1/get?isbn=";

    private final OkHttpClient client;

    public BookApiClient() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build();
    }

    /**
     * ISBNで書誌情報を取得する。
     * 通信失敗・該当なし・書名が空のいずれの場合も空のOptionalを返す。
     * （呼び出し側は空の場合に手入力へフォールバックする）
     *
     * @throws IOException 通信に失敗した場合
     */
    public Optional<BookInfo> fetchByIsbn(String isbn) throws IOException {
        Request request = new Request.Builder()
                .url(ENDPOINT + isbn)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return Optional.empty();
            }
            String json = response.body().string();
            return parse(json, isbn);
        }
    }

    /**
     * openBDのレスポンスJSONから書誌情報を抽出する。
     * パッケージ内から単体テストできるよう分離している。
     */
    static Optional<BookInfo> parse(String json, String isbn) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonArray()) {
            return Optional.empty();
        }
        JsonArray arr = root.getAsJsonArray();
        if (arr.isEmpty() || arr.get(0).isJsonNull()) {
            return Optional.empty();
        }
        JsonObject first = arr.get(0).getAsJsonObject();
        if (!first.has("summary") || first.get("summary").isJsonNull()) {
            return Optional.empty();
        }
        JsonObject summary = first.getAsJsonObject("summary");
        String title = optString(summary, "title");
        String author = optString(summary, "author");
        if (title == null || title.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new BookInfo(isbn, title, author == null ? "" : author));
    }

    private static String optString(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return null;
    }
}
