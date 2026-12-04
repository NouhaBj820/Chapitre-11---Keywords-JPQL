package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;

@Component
public class RapportFactory {

    private final SimpleRapport simpleRapport;
    private final ConsoleRapportDecorator consoleRapportDecorator;

    public RapportFactory(SimpleRapport simpleRapport, ConsoleRapportDecorator consoleRapportDecorator) {
        this.simpleRapport = simpleRapport;
        this.consoleRapportDecorator = consoleRapportDecorator;
    }

    public IRapport createRapport(String type) {
        if ("CONSOLE".equalsIgnoreCase(type)) {
            return consoleRapportDecorator;
        }
        return simpleRapport;
    }
}
