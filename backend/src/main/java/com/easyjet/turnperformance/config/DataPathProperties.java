package com.easyjet.turnperformance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.data")
public class DataPathProperties {

    /**
     * Path to turn-events.json (relative to process working directory unless absolute).
     */
    private String eventsPath = "../data/turn-events.json";

    /**
     * Path to airport-slas.md.
     */
    private String slasPath = "../data/airport-slas.md";

    public String getEventsPath() {
        return eventsPath;
    }

    public void setEventsPath(String eventsPath) {
        this.eventsPath = eventsPath;
    }

    public String getSlasPath() {
        return slasPath;
    }

    public void setSlasPath(String slasPath) {
        this.slasPath = slasPath;
    }
}
