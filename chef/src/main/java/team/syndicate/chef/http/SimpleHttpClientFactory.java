package team.syndicate.chef.http;

import io.maestro3.chef.client.http.client.ICloseableHttpClientFactory;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLSocketFactory;

@Service
public class SimpleHttpClientFactory implements ICloseableHttpClientFactory {
    @Override
    public HttpClient getHttpClient() {
        return HttpClientBuilder.create().build();
    }

    @Override
    public HttpClient getCountedHttpClient(String key) {
        return getHttpClient();
    }

    @Override
    public HttpClient getHttpClient(RequestConfig requestConfig) {
        return HttpClientBuilder.create().setDefaultRequestConfig(requestConfig).build();
    }

    @Override
    public HttpClient getHttpClient(boolean addFakeSocketFactory) {
        if (!addFakeSocketFactory) {
            return getHttpClient();
        }
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                .register("https", new FakeSSLConnectionSocketFactory())
                .build();
        PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
        return HttpClientBuilder.create().setConnectionManager(cm).build();
    }

    private static class FakeSSLConnectionSocketFactory extends org.apache.http.conn.ssl.SSLSocketFactory {
        public FakeSSLConnectionSocketFactory() {
            super((SSLSocketFactory) SSLSocketFactory.getDefault(), null, null, null);
        }
    }
}
