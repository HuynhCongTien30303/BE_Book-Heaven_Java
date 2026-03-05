package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Data;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

@Data
public class ReqLoginGoogleDTO {
    private String idToken;
}
