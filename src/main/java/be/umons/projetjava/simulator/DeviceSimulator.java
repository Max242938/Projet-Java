package be.umons.projetjava.simulator;
import be.umons.projetjava.domain.*;
import be.umons.projetjava.service.*;
import java.time.LocalDate;
import java.util.Random;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
@Component
@Order(1)
@Profile("!test")
public class DeviceSimulator implements CommandLineRunner {
    private final DeviceService deviceService;
    private final DeviceEventService eventService;
    private final Random random = new Random();
    public DeviceSimulator(DeviceService deviceService, DeviceEventService eventService) {
        this.deviceService = deviceService;
        this.eventService = eventService;
    }
    @Override public void run(String... args) {
        if (deviceService.findAll().isEmpty()) {
            System.out.println("\n[Simulateur] Initialisation des appareils et simulation...");
            Device camera = deviceService.save(new CameraDevice("Camera Entree", DeviceStatus.ACTIVE, LocalDate.now(), 50.0, 0.0));
            Device thermo = deviceService.save(new ThermometerDevice("Thermometre Salon", DeviceStatus.ACTIVE, LocalDate.now(), 25.0, 20.0));
            deviceService.save(new CameraDevice("Camera Garage", DeviceStatus.MAINTENANCE, LocalDate.now(), 40.0, 0.0));
            sendAndPrint(new DeviceMessage(camera.getId(), 20.0, "Passage normal devant l'entree"));
            sendAndPrint(new DeviceMessage(camera.getId(), 60.0, "Mouvement suspect devant l'entree"));
            sendAndPrint(new DeviceMessage(camera.getId(), 85.0, "Intrusion detectee a l'entree !"));
            sendAndPrint(new DeviceMessage(thermo.getId(), 20.5, "Temperature ambiante normale"));
            sendAndPrint(new DeviceMessage(thermo.getId(), 23.5, "Hausse rapide de la temperature"));
            sendAndPrint(new DeviceMessage(thermo.getId(), 31.0, "Surchauffe detectee dans le salon !"));
        }
        startBackgroundLoop();
    }
    private void startBackgroundLoop() {
        Thread simulatorThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(10000);
                    for (Device device : deviceService.findAll()) {
                        if (device.getStatus() != DeviceStatus.ACTIVE) continue;
                        if (device.getDeviceType() == DeviceType.CAMERA) {
                            double motion = Math.round((10.0 + random.nextDouble() * 85.0) * 100.0) / 100.0;
                            eventService.process(new DeviceMessage(device.getId(), motion, null));
                        } else if (device.getDeviceType() == DeviceType.THERMOMETER) {
                            double temp = Math.round((15.0 + random.nextDouble() * 16.0) * 100.0) / 100.0;
                            eventService.process(new DeviceMessage(device.getId(), temp, null));
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Erreur simulateur : " + e.getMessage());
                }
            }
        }, "device-simulator");
        simulatorThread.setDaemon(true);
        simulatorThread.start();
    }
    private void sendAndPrint(DeviceMessage message) {
        DeviceEvent event = eventService.process(message);
        if (event == null) System.out.println("[Simulateur] Mesure recue (appareil=" + message.getDeviceId() + ", valeur=" + message.getValue() + ") -> normal.");
        else System.out.println("[Simulateur] Evenement : " + event.getEventType() + " (appareil=" + event.getDeviceId() + ", valeur=" + event.getValue() + ")");
    }
}
