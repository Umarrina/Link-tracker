package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class CommandDispatcher {
    private final Map<String, Command> commands =  new HashMap<>();

    public CommandDispatcher() {
        commands.put("/start", new StartCommand());
        commands.put("/help", new HelpCommand());
    }

    public String dispatch(String command) {
        if (commands.containsKey(command)) {
            return commands.get(command).execute();
        } else {
            return "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
        }
    }
}
