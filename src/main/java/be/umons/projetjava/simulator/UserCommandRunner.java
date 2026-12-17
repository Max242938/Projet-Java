package be.umons.projetjava.simulator;
import be.umons.projetjava.domain.*;
import be.umons.projetjava.observer.ObserverManager;
import be.umons.projetjava.service.*;
import be.umons.projetjava.visitor.*;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
@Component
@Order(2)
@Profile("!test")
public class UserCommandRunner implements CommandLineRunner {
    private final DeviceService deviceService;
    private final DeviceEventService eventService;
    private final ObserverManager observerManager;
    private final VisitorManager visitorManager;
    public UserCommandRunner(DeviceService deviceService, DeviceEventService eventService, ObserverManager observerManager, VisitorManager visitorManager) {
        this.deviceService = deviceService;
        this.eventService = eventService;
        this.observerManager = observerManager;
        this.visitorManager = visitorManager;
    }
    @Override public void run(String... args) { new Thread(this::runInteractiveMenu, "smarthome-console").start(); }
    private void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) break;
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listDevices();
                    case "2" -> listEvents();
                    case "3" -> sendSimulatedMessage(scanner);
                    case "4" -> changeDeviceStatus(scanner);
                    case "5" -> manageObservers(scanner);
                    case "6" -> runVisitorMenu(scanner);
                    case "0" -> { running = false; System.out.println("Arret de l'application."); System.exit(0); }
                    default -> System.out.println("Choix invalide.");
                }
            } catch (Exception ex) { System.out.println("Erreur : " + ex.getMessage()); }
        }
    }
    private void printMenu() {
        System.out.println("\nMenu Smart Home :");
        System.out.println("1. Lister les appareils\n2. Lister les evenements\n3. Envoyer un message simule\n4. Changer l'etat d'un appareil\n5. Gerer les observateurs (attach / detach / config)\n6. Executer un visiteur et exporter en PDF\n0. Quitter");
        System.out.print("Choix : ");
    }
    private void listDevices() {
        List<Device> devices = deviceService.findAll();
        System.out.println("\nAppareils :");
        if (devices.isEmpty()) System.out.println("(Aucun appareil)");
        else for (Device d : devices) System.out.println(d);
    }
    private void listEvents() {
        List<DeviceEvent> events = eventService.findAllEvents();
        System.out.println("\nEvenements (" + events.size() + ") :");
        if (events.isEmpty()) System.out.println("(Aucun evenement)");
        else for (DeviceEvent e : events) System.out.println(e);
    }
    private void sendSimulatedMessage(Scanner scanner) {
        listDevices();
        System.out.print("ID de l'appareil : ");
        Long deviceId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Valeur mesuree : ");
        Double value = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Message facultatif : ");
        DeviceEvent event = eventService.process(new DeviceMessage(deviceId, value, scanner.nextLine().trim()));
        System.out.println(event == null ? "Aucun evenement cree (mesure normale ou appareil non actif)." : "Evenement cree : " + event);
    }
    private void changeDeviceStatus(Scanner scanner) {
        listDevices();
        System.out.print("ID de l'appareil : ");
        Long deviceId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Nouvel etat (ACTIVE, INACTIVE, MAINTENANCE) : ");
        System.out.println("Appareil mis a jour : " + deviceService.updateStatus(deviceId, DeviceStatus.valueOf(scanner.nextLine().trim().toUpperCase())));
    }
    private void manageObservers(Scanner scanner) {
        System.out.println("\nDisponibles : " + observerManager.getAvailableObserverNames());
        System.out.println("Actifs      : " + observerManager.getActiveObserverNames());
        System.out.print("Action (attach / detach / config / retour) : ");
        String action = scanner.nextLine().trim().toLowerCase();
        if ("retour".equals(action) || action.isEmpty()) return;
        System.out.print("Nom de l'observateur : ");
        String name = scanner.nextLine().trim();
        if ("attach".equals(action)) observerManager.attach(name);
        else if ("detach".equals(action)) observerManager.detach(name);
        else if ("config".equals(action)) {
            System.out.print("Parametre (recipient, level, prefix) : ");
            String key = scanner.nextLine().trim();
            System.out.print("Valeur : ");
            observerManager.configureObserver(name, key, scanner.nextLine().trim());
        } else System.out.println("Action inconnue.");
        System.out.println("Actifs : " + observerManager.getActiveObserverNames());
    }
    private void runVisitorMenu(Scanner scanner) {
        System.out.println("\nVisiteurs disponibles : " + visitorManager.getAvailableVisitorNames());
        System.out.print("Nom du visiteur (status / report) : ");
        String visitorName = scanner.nextLine().trim();
        System.out.print("ID appareil (Entree pour tous) : ");
        String idInput = scanner.nextLine().trim();
        DeviceVisitor visitor = idInput.isEmpty() ? visitorManager.accept(visitorName) : visitorManager.accept(visitorName, Long.parseLong(idInput));
        System.out.println("\n" + visitor.getReportText());
        if (visitor.getLastPdfPath() != null) System.out.println("PDF sauvegarde : " + visitor.getLastPdfPath().toAbsolutePath());
    }
}
