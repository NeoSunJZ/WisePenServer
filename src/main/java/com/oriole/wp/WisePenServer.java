package com.oriole.wp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.*;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.TimeZone;

@Slf4j
@SpringBootApplication
@Configuration
public class WisePenServer {

	public static void main(String[] args) {
		SpringApplication.run(WisePenServer.class, args);
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
		disableSSLVerification();
		log.info("Start SUCCESS~");
	}

	private static void disableSSLVerification() {
		try {
			// 创建不验证证书链的 TrustManager
			TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
				@Override
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				@Override
				public void checkClientTrusted(X509Certificate[] certs, String authType) {
				}
				@Override
				public void checkServerTrusted(X509Certificate[] certs, String authType) {
				}
			}
			};

			// 安装 TrustManager
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, trustAllCerts, new java.security.SecureRandom());
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// 创建验证所有主机名的 HostnameVerifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				@Override
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			// 安装 HostnameVerifier
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (NoSuchAlgorithmException e) {
			log.error("disableSSLVerification error", e);
		} catch (KeyManagementException e) {
			log.error("disableSSLVerification error", e);
		}
	}
}