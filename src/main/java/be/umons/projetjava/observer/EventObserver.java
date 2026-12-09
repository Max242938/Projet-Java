package be.umons.projetjava.observer;
import be.umons.projetjava.domain.DeviceEvent;
public interface EventObserver {
    void update(DeviceEvent event);
    default void setParameter(String key, String value) {}
}
