package test.controller;

import java.nio.charset.StandardCharsets;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DeliverCallback;

/** Consommateur autonome : java ... test.controller.PatientQrConsumer */
public final class PatientQrConsumer {
    private PatientQrConsumer() { }

    public static void main(String[] args) {
        PatientQrQueue.ConnectionHolder holder = new PatientQrQueue.ConnectionHolder();
        try {
            Channel channel = PatientQrQueue.connect(holder);
            channel.basicQos(1);
            DeliverCallback callback = (tag, delivery) -> {
                long patientId;
                try {
                    patientId = Long.parseLong(new String(delivery.getBody(), StandardCharsets.UTF_8).trim());
                    Patient patient = new PatientRepository().findById(patientId);
                    if (patient == null) {
                        System.err.println("Patient " + patientId + " introuvable; message ignoré.");
                    } else {
                        PatientQrGenerator.generate(patient);
                        System.out.println("QR créé pour le patient " + patientId);
                    }
                    channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                } catch (Exception e) {
                    System.err.println("Génération QR échouée, message remis en file : " + e.getMessage());
                    try { channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, true); }
                    catch (Exception nackError) { System.err.println("Impossible de remettre le message en file : " + nackError.getMessage()); }
                }
            };
            channel.basicConsume(PatientQrQueue.QUEUE, false, callback, tag -> { });
            System.out.println("Consommateur actif sur la file " + PatientQrQueue.QUEUE);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { channel.close(); } catch (Exception ignored) { }
                try { holder.connection.close(); } catch (Exception ignored) { }
            }));
        } catch (Exception e) {
            System.err.println("Impossible de démarrer le consommateur RabbitMQ : " + e.getMessage());
            System.exit(1);
        }
    }
}
