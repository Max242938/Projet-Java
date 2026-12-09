package be.umons.projetjava.observer;
import be.umons.projetjava.domain.DeviceEvent;
import be.umons.projetjava.domain.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class AlarmObserver implements EventObserver {
    private static final Logger log = LoggerFactory.getLogger(AlarmObserver.class);
    private String level = "HIGH";
    public String getLevel() { return level; }
    @Override public void setParameter(String key, String value) {
        if ("level".equalsIgnoreCase(key)) this.level = value;
    }
    @Override public void update(DeviceEvent event) {
        if (event.getEventType() == EventType.INTRUSION_DETECTED || event.getEventType() == EventType.TEMPERATURE_ABNORMAL) {
            String text = "[ALARME] ALERTE DECLENCHEE (niveau=" + level + ") : appareil=" + event.getDeviceId() + ", type=" + event.getEventType() + ", valeur=" + event.getValue();
            log.warn(text);
            System.out.println(text);
        }
    }
}
