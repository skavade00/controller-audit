package io.github.controlleraudit.web;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AuditMaskerTest {

    private final AuditMasker masker = new AuditMasker();

    @Test
    void masksJsonFields() {
        String out = masker.maskBody("{\"user\":\"a\",\"password\":\"p@ss\",\"nested\":{\"token\":123}}",
                Set.of("password", "token"));
        assertThat(out).contains("\"password\":\"****\"").contains("\"token\":\"****\"")
                .contains("\"user\":\"a\"").doesNotContain("p@ss");
    }

    @Test
    void masksTruncatedJson() {
        assertThat(masker.maskBody("{\"password\":\"abc", Set.of("password"))).doesNotContain("abc");
    }

    @Test
    void masksFormFields() {
        assertThat(masker.maskBody("a=1&password=xyz&b=2", Set.of("password")))
                .isEqualTo("a=1&password=****&b=2");
    }

    @Test
    void masksHeadersCaseInsensitively() {
        Map<String, List<String>> out = masker.maskHeaders(
                Map.of("Authorization", List.of("Bearer x"), "Accept", List.of("*/*")), Set.of("authorization"));
        assertThat(out.get("Authorization")).containsExactly("****");
        assertThat(out.get("Accept")).containsExactly("*/*");
    }

    @Test
    void masksQueryValuesPreservingOrderAndRepeats() {
        String out = masker.maskQuery(
                "name=bob&password=hunter2&access_token=abc123&password=again&ok=1",
                Set.of("password", "access_token"));
        assertThat(out).isEqualTo("name=bob&password=****&access_token=****&password=****&ok=1");
    }

    @Test
    void masksQueryNamesCaseInsensitivelyAndUrlEncoded() {
        String out = masker.maskQuery(
                "Password=secret&access%5Ftoken=tok&plain=keep",
                Set.of("password", "access_token"));
        assertThat(out).isEqualTo("Password=****&access%5Ftoken=****&plain=keep");
    }

    @Test
    void maskQueryLeavesNullEmptyAndUnmatchedAlone() {
        assertThat(masker.maskQuery(null, Set.of("password"))).isNull();
        assertThat(masker.maskQuery("", Set.of("password"))).isEmpty();
        assertThat(masker.maskQuery("a=1&b=2", Set.of("password"))).isEqualTo("a=1&b=2");
        assertThat(masker.maskQuery("flag&name=bob", Set.of("password"))).isEqualTo("flag&name=bob");
    }

    @Test
    void masksExceptionMessages() {
        String out = masker.maskMessage(
                "java.lang.IllegalArgumentException: bad password=hunter2 token=xyz",
                Set.of("password", "token"));
        assertThat(out)
                .contains("password=****")
                .contains("token=****")
                .doesNotContain("hunter2")
                .doesNotContain("xyz");
    }
}
