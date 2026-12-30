'''
Загрузка cacerts без перезагрузки сервиса.
'''

import javax.net.ssl.*
import java.security.KeyStore
import java.io.FileInputStream
import com.atlassian.jira.component.ComponentAccessor

def log = log
def cacertsPath = System.getProperty("java.home") + "/lib/security/cacerts"
def storePass = "changeit"  // пароль по умолчанию

try {
    // Загружаем обновленный keystore
    KeyStore trustStore = KeyStore.getInstance("JKS")
    trustStore.load(new FileInputStream(cacertsPath), storePass.toCharArray())
    
    // Создаем новый TrustManagerFactory
    TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
    tmf.init(trustStore)
    
    // Получаем X509TrustManagers
    def trustManagers = tmf.getTrustManagers()
    def x509TrustManagers = trustManagers.findAll { it instanceof X509TrustManager }
    
    // Обновляем default SSLContext (глобально для JVM)
    SSLContext context = SSLContext.getInstance("TLS")
    context.init(null, x509TrustManagers as X509TrustManager[], null)
    SSLContext.setDefault(context)
    
    log.info("Truststore reloaded from ${cacertsPath} dynamically")
} catch (Exception e) {
    log.error("Failed to reload truststore: ${e.message}", e)
}