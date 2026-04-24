package com.example.membermanagement.bootstrap.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * refresh token을 HttpOnly 쿠키로 다루기 위한 공통 설정값을 모은다.
 */
@ConfigurationProperties(prefix = "security.refresh-cookie")
public class RefreshCookieProperties {

    private String name;
    private String path;
    private boolean secure;
    private boolean httpOnly;
    private String sameSite;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    public boolean isHttpOnly() {
        return httpOnly;
    }

    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    public String getSameSite() {
        return sameSite;
    }

    public void setSameSite(String sameSite) {
        this.sameSite = sameSite;
    }
}
