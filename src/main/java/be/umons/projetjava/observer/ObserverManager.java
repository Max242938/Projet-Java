package be.umons.projetjava.observer;
import be.umons.projetjava.domain.DeviceEvent;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
@Service
public class ObserverManager {
    private final Map<String, EventObserver> availableObservers;
    private final Map<String, EventObserver> attachedObservers = new ConcurrentHashMap<>();
    public ObserverManager(Map<String, EventObserver> availableObservers) {
        this.availableObservers = availableObservers;
        for (String beanName : availableObservers.keySet()) attach(beanName);
    }
    private String resolveBeanName(String observerName) {
        if (observerName == null) throw new IllegalArgumentException("Observateur inconnu : null");
        String trimmed = observerName.trim();
        if (availableObservers.containsKey(trimmed)) return trimmed;
        for (String key : availableObservers.keySet()) {
            if (key.equalsIgnoreCase(trimmed) || key.equalsIgnoreCase(trimmed + "Observer")) return key;
        }
        throw new IllegalArgumentException("Observateur inconnu : " + observerName);
    }
    private EventObserver getObserverOrThrow(String observerName) {
        return availableObservers.get(resolveBeanName(observerName));
    }
    public void attach(String observerName) {
        String beanName = resolveBeanName(observerName);
        attachedObservers.put(beanName, availableObservers.get(beanName));
        System.out.println("[ObserverManager] Observateur attache : " + beanName);
    }
    public void detach(String observerName) {
        String beanName = resolveBeanName(observerName);
        attachedObservers.remove(beanName);
        System.out.println("[ObserverManager] Observateur detache : " + beanName);
    }
    public boolean isAttached(String observerName) { return attachedObservers.containsKey(resolveBeanName(observerName)); }
    public void notifyAll(DeviceEvent event) {
        for (EventObserver observer : attachedObservers.values()) observer.update(event);
    }
    public void configureObserver(String observerName, String key, String value) {
        getObserverOrThrow(observerName).setParameter(key, value);
    }
    public Map<String, EventObserver> getAvailableObservers() { return availableObservers; }
    public Map<String, EventObserver> getAttachedObservers() { return attachedObservers; }
    public List<String> getAvailableObserverNames() { return new ArrayList<>(availableObservers.keySet()); }
    public List<String> getActiveObserverNames() { return new ArrayList<>(attachedObservers.keySet()); }
}
