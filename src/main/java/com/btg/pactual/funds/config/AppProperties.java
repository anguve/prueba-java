package com.btg.pactual.funds.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Security security = new Security();
    private long initialBalanceCop = 500_000L;

    public Jwt getJwt() {
        return jwt;
    }

    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }

    public long getInitialBalanceCop() {
        return initialBalanceCop;
    }

    public void setInitialBalanceCop(long initialBalanceCop) {
        this.initialBalanceCop = initialBalanceCop;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    public static class Security {
        private boolean enableHsts;

        public boolean isEnableHsts() {
            return enableHsts;
        }

        public void setEnableHsts(boolean enableHsts) {
            this.enableHsts = enableHsts;
        }
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86_400_000L;
        /** Skew de reloj al validar exp (segundos). */
        private long clockSkewSeconds = 60;
        /** Emisor opcional; si se define, se incluye en el token y se exige al validar. */
        private String issuer;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }

        public long getClockSkewSeconds() {
            return clockSkewSeconds;
        }

        public void setClockSkewSeconds(long clockSkewSeconds) {
            this.clockSkewSeconds = clockSkewSeconds;
        }

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }
    }
}
