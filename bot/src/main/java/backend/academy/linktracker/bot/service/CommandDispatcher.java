package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

@Service
public class CommandDispatcher {
    private static final Logger log = LoggerFactory.getLogger(CommandDispatcher.class);
    private final Map<String, Command> commands = new HashMap<>();

    public CommandDispatcher() {
        commands.put("/start", new StartCommand());
        commands.put("/help", new HelpCommand());
    }

    public String dispatch(String command) {
        MDC.put("command", command);
        try {
            if (commands.containsKey(command)) {
                MDC.put("status", "found");
                log.info("Dispatching command");
                return commands.get(command).execute();
            } else {
                MDC.put("status", "not_found");
                log.warn("Unknown command received");
                return "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
            }
        } finally {
            MDC.remove("status");
            MDC.remove("command");
        }
    }
}
