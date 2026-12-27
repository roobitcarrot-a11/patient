package test.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.concurrent.TimeoutException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/** Configuration et publication des travaux de génération de QR. */
final class PatientQrQueue {
    static final String QUEUE = "patient.qr.generate";
    private static final Properties CONFIG = loadConfig();

    private PatientQrQueue() { }

    static Channel connect(ConnectionHolder holder) throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(CONFIG.getProperty("rabbitmq.host", "localhost").trim());
        factory.setPort(Integer.parseInt(CONFIG.getProperty("rabbitmq.port", "5672").trim()));
        factory.setUsername(CONFIG.getProperty("rabbitmq.username", "guest").trim());
        factory.setPassword(CONFIG.getProperty("rabbitmq.password", "guest"));
        factory.setVirtualHost(CONFIG.getProperty("rabbitmq.virtual-host", "/").trim());
        factory.setConnectionTimeout(Integer.parseInt(CONFIG.getProperty("rabbitmq.connection-timeout-ms", "5000")));
        holder.connection = factory.newConnection("patient-qr");
        Channel channel = holder.connection.createChannel();
        channel.queueDeclare(QUEUE, true, false, false, null);
        return channel;
    }

    static void publish(long patientId) throws Exception {
        ConnectionHolder holder = new ConnectionHolder();
        try {
            Channel channel = connect(holder);
            try {
                channel.confirmSelect();
                byte[] body = Long.toString(patientId).getBytes(StandardCharsets.UTF_8);
                channel.basicPublish("", QUEUE,
                        com.rabbitmq.client.MessageProperties.PERSISTENT_TEXT_PLAIN, body);
                if (!channel.waitForConfirms(5000)) throw new IOException("RabbitMQ n'a pas confirmé le message.");
            } finally {
                channel.close();
            }
        } finally {
            if (holder.connection != null) holder.connection.close();
        }
    }

    private static Properties loadConfig() {
        Properties p = new Properties();
        try (InputStream in = PatientQrQueue.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire application.properties", e);
        }
    }

    static final class ConnectionHolder { Connection connection; }
}
