package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.github")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class GithubProperties {

    @NotEmpty
    private String token;

    @NotBlank
    private String baseUrl = "https://api.github.com";

    @Pattern(regexp = "^https?://github\\.com/([^/]+)/([^/]+)/?$")
    private String urlPattern = "https?://github\\.com/([^/]+)/([^/]+)/?";
}
