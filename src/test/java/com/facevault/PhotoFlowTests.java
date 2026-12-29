package com.facevault;

import com.facevault.events.repository.EventMemberRepo;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.repository.PhotoRepo;
import com.facevault.events.repository.UserRepo;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PhotoFlowTests {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3};

    @Value("${local.server.port}")
    int port;
    @Value("${app.upload-dir}")
    String uploadDir;
    @Autowired
    PhotoRepo photoRepo;
    @Autowired
    EventMemberRepo eventMemberRepo;
    @Autowired
    EventRepo eventRepo;
    @Autowired
    UserRepo userRepo;

    final HttpClient client = HttpClient.newHttpClient();
    String organiserId, organiser, guestId, guest, stranger, eventId, joinCode;

    @BeforeEach
    void setUp() throws Exception {
        photoRepo.deleteAll();
        eventMemberRepo.deleteAll();
        eventRepo.deleteAll();
        userRepo.deleteAll();
        organiserId = register("organiser@example.com");
        organiser = token("organiser@example.com");
        guestId = register("guest@example.com");
        guest = token("guest@example.com");
        register("stranger@example.com");
        stranger = token("stranger@example.com");
        HttpResponse<String> event = send("POST", "/events", organiser, "{\"name\":\"Party\",\"description\":\"Fun\"}");
        assertThat(event.statusCode()).isEqualTo(201);
        assertThat(JsonPath.<String>read(event.body(), "$.organiserId")).isEqualTo(organiserId);
        eventId = JsonPath.read(event.body(), "$.id");
        joinCode = JsonPath.read(event.body(), "$.joinCode");
        assertThat(join(guest, joinCode).statusCode()).isEqualTo(200);
    }

    HttpRequest.Builder request(String path, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        return token == null ? builder : builder.header("Authorization", "Bearer " + token);
    }

    HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        return client.send(request(path, token)
                .header("Content-Type", "application/json")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    String register(String email) throws Exception {
        return JsonPath.read(send("POST", "/auth/register", null,
                "{\"name\":\"T\",\"email\":\"" + email + "\",\"password\":\"password123\"}").body(), "$.uuid");
    }

    String token(String email) throws Exception {
        return JsonPath.read(send("POST", "/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"password123\"}").body(), "$.token");
    }

    HttpResponse<String> upload(String event, String token, byte[] bytes, String caption) throws Exception {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(("--XX\r\nContent-Disposition: form-data; name=\"caption\"\r\n\r\n" + caption
                + "\r\n--XX\r\nContent-Disposition: form-data; name=\"file\"; filename=\"../../evil.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(bytes);
        body.write("\r\n--XX--\r\n".getBytes(StandardCharsets.UTF_8));
        return client.send(request("/events/" + event + "/photos", token)
                .header("Content-Type", "multipart/form-data; boundary=XX")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    String uploadAsGuest() throws Exception {
        HttpResponse<String> response = upload(eventId, guest, PNG, "hello");
        assertThat(response.statusCode()).isEqualTo(201);
        return JsonPath.read(response.body(), "$.id");
    }

    Path storedFile(String photoId) {
        return Path.of(uploadDir).resolve(photoRepo.findById(UUID.fromString(photoId)).orElseThrow().getStoredName());
    }

    @Test
    void uploadReadUpdateAndDelete() throws Exception {
        String id = uploadAsGuest();
        Path file = storedFile(id);
        assertThat(file).exists();

        HttpResponse<String> list = send("GET", "/events/" + eventId + "/photos", organiser, null);
        assertThat(JsonPath.<Integer>read(list.body(), "$.length()")).isEqualTo(1);
        HttpResponse<String> one = send("GET", "/photos/" + id, guest, null);
        assertThat(JsonPath.<String>read(one.body(), "$.eventId")).isEqualTo(eventId);
        assertThat(JsonPath.<String>read(one.body(), "$.uploadedBy")).isEqualTo(guestId);

        HttpResponse<byte[]> image = client.send(request("/photos/" + id + "/file", guest).build(),
                HttpResponse.BodyHandlers.ofByteArray());
        assertThat(image.body()).isEqualTo(PNG);
        assertThat(image.headers().firstValue("Content-Type")).hasValue("image/png");

        HttpResponse<String> updated = send("POST", "/photos/" + id, guest, "{\"caption\":\"new\"}");
        assertThat(JsonPath.<String>read(updated.body(), "$.caption")).isEqualTo("new");
        assertThat(send("DELETE", "/photos/" + id, guest, null).statusCode()).isEqualTo(200);
        assertThat(send("GET", "/photos/" + id, guest, null).statusCode()).isEqualTo(404);
        assertThat(file).doesNotExist();
    }

    @Test
    void badUploadsAreRejected() throws Exception {
        assertThat(upload(eventId, null, PNG, "x").statusCode()).isEqualTo(401);
        assertThat(upload(eventId, guest, "<script>".getBytes(StandardCharsets.UTF_8), "x").statusCode()).isEqualTo(400);
        assertThat(upload(eventId, guest, new byte[0], "x").statusCode()).isEqualTo(400);
        assertThat(upload(eventId, guest, PNG, "x".repeat(501)).statusCode()).isEqualTo(400);
        assertThat(upload(UUID.randomUUID().toString(), guest, PNG, "x").statusCode()).isEqualTo(404);
        assertThat(upload(eventId, guest, new byte[10 * 1024 * 1024 + 1], "x").statusCode()).isEqualTo(413);
        assertThat(photoRepo.count()).isZero();
    }

    @Test
    void onlyAllowedPeopleCanChangePhotosAndEvents() throws Exception {
        String id = uploadAsGuest();
        assertThat(send("POST", "/photos/" + id, organiser, "{\"caption\":\"no\"}").statusCode()).isEqualTo(403);
        assertThat(send("DELETE", "/photos/" + id, stranger, null).statusCode()).isEqualTo(403);
        assertThat(send("DELETE", "/photos/" + id, organiser, null).statusCode()).isEqualTo(200);

        String update = "{\"name\":\"X\",\"description\":\"Y\"}";
        assertThat(send("POST", "/events/" + eventId, guest, update).statusCode()).isEqualTo(403);
        assertThat(send("DELETE", "/events/" + eventId, guest, null).statusCode()).isEqualTo(403);
        assertThat(send("POST", "/events/" + eventId, organiser, update).statusCode()).isEqualTo(200);
    }

    @Test
    void deletingEventsAndUsersKeepsDataConsistent() throws Exception {
        Path file = storedFile(uploadAsGuest());
        assertThat(send("DELETE", "/user/" + organiserId, organiser, null).statusCode()).isEqualTo(409);
        assertThat(send("DELETE", "/user/" + guestId, guest, null).statusCode()).isEqualTo(409);

        assertThat(send("DELETE", "/events/" + eventId, organiser, null).statusCode()).isEqualTo(200);
        assertThat(photoRepo.count()).isZero();
        assertThat(file).doesNotExist();
        assertThat(send("DELETE", "/user/" + guestId, guest, null).statusCode()).isEqualTo(200);
        assertThat(send("POST", "/events", guest, "{\"name\":\"Z\"}").statusCode()).isEqualTo(401);
    }

    HttpResponse<String> join(String token, String code) throws Exception {
        return send("POST", "/events/join", token, "{\"joinCode\":\"" + code + "\"}");
    }

    String joinCodeSeenBy(String token) throws Exception {
        String single = JsonPath.read(send("GET", "/events/" + eventId, token, null).body(), "$.joinCode");
        String listed = JsonPath.read(send("GET", "/events", token, null).body(), "$[0].joinCode");
        assertThat(listed).isEqualTo(single);
        return single;
    }

    @Test
    void strangersCannotSeePhotosOrJoinCodeUntilTheyJoin() throws Exception {
        String id = uploadAsGuest();
        assertThat(upload(eventId, stranger, PNG, "x").statusCode()).isEqualTo(403);
        for (String path : new String[]{"/events/" + eventId + "/photos", "/photos/" + id, "/photos/" + id + "/file"}) {
            assertThat(send("GET", path, stranger, null).statusCode()).as(path).isEqualTo(403);
        }
        assertThat(joinCodeSeenBy(stranger)).isNull();
        assertThat(joinCodeSeenBy(guest)).isEqualTo(joinCode);
        assertThat(joinCodeSeenBy(organiser)).isEqualTo(joinCode);

        assertThat(join(stranger, "WRONG!").statusCode()).isEqualTo(404);
        assertThat(join(stranger, "").statusCode()).isEqualTo(400);
        assertThat(join(stranger, joinCode.toLowerCase()).statusCode()).isEqualTo(200);
        assertThat(join(stranger, joinCode).statusCode()).isEqualTo(200);
        assertThat(join(organiser, joinCode).statusCode()).isEqualTo(200);
        assertThat(eventMemberRepo.count()).isEqualTo(2);
        assertThat(send("GET", "/photos/" + id, stranger, null).statusCode()).isEqualTo(200);
        assertThat(upload(eventId, stranger, PNG, "x").statusCode()).isEqualTo(201);
    }

    @Test
    void organiserChoosesWhoCanUpload() throws Exception {
        String path = "/events/" + eventId;
        HttpResponse<String> updated = send("POST", path, organiser,
                "{\"name\":\"Party\",\"uploadPermission\":\"ORGANISER_ONLY\"}");
        assertThat(JsonPath.<String>read(updated.body(), "$.uploadPermission")).isEqualTo("ORGANISER_ONLY");
        assertThat(upload(eventId, guest, PNG, "x").statusCode()).isEqualTo(403);
        assertThat(upload(eventId, organiser, PNG, "x").statusCode()).isEqualTo(201);
        assertThat(send("GET", path + "/photos", guest, null).statusCode()).isEqualTo(200);

        // Leaving the setting out keeps it
        updated = send("POST", path, organiser, "{\"name\":\"Renamed\"}");
        assertThat(JsonPath.<String>read(updated.body(), "$.uploadPermission")).isEqualTo("ORGANISER_ONLY");
        assertThat(send("POST", path, guest, "{\"name\":\"P\",\"uploadPermission\":\"MEMBERS\"}").statusCode()).isEqualTo(403);
        assertThat(send("POST", path, organiser, "{\"name\":\"P\",\"uploadPermission\":\"WRONG\"}").statusCode()).isEqualTo(400);

        send("POST", path, organiser, "{\"name\":\"P\",\"uploadPermission\":\"MEMBERS\"}");
        assertThat(upload(eventId, guest, PNG, "x").statusCode()).isEqualTo(201);

        HttpResponse<String> created = send("POST", "/events", organiser,
                "{\"name\":\"Shoot\",\"uploadPermission\":\"ORGANISER_ONLY\"}");
        assertThat(JsonPath.<String>read(created.body(), "$.uploadPermission")).isEqualTo("ORGANISER_ONLY");
    }

    @Test
    void membersCanDeleteTheirAccount() throws Exception {
        assertThat(send("DELETE", "/user/" + guestId, guest, null).statusCode()).isEqualTo(200);
        assertThat(eventMemberRepo.count()).isZero();
    }
}
