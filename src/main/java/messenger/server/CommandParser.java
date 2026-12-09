package messenger.server;

import messenger.exception.InvalidCommandException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommandParser {
    public Command parse(String input) throws InvalidCommandException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }
        String[] parts = input.trim().split("\\s+", 2);
        String name = parts[0].toUpperCase();
        String arguments = "";

        if (parts.length > 1) {
            arguments = parts[1].trim();
        }
        List<String> args = new ArrayList<>();
        switch (name) {
            case "REGISTER":
            case "LOGIN":
                String[] loginParts = arguments.split("\\s+");
                if (arguments.isEmpty() || loginParts.length != 2) {
                    throw new InvalidCommandException("Usage: " + name + " <username> <password>");
                }
                args.add(loginParts[0]);
                args.add(loginParts[1]);
                break;

            case "MSG":
                if (arguments.isEmpty()) {
                    throw new InvalidCommandException("Usage: MSG <message>");
                }
                args.add(arguments);
                break;

            case "HISTORY":
            case "USERS":
            case "QUIT":
            case "ROOMS":
                if (!arguments.isEmpty()) {
                    throw new InvalidCommandException("Usage: " + name);
                }
                break;

            case "JOIN":
                if (arguments.isEmpty() || arguments.split("\\s+").length != 1) {
                    throw new InvalidCommandException("Usage: JOIN <room>");
                }
                args.add(arguments);
                break;

            case "W":
                String[] privateMessageParts = arguments.split("\\s+", 2);
                if (arguments.isEmpty() || privateMessageParts.length != 2
                        || privateMessageParts[1].trim().isEmpty()) {
                    throw new InvalidCommandException("Usage: W <username> <message>");
                }
                args.add(privateMessageParts[0]);
                args.add(privateMessageParts[1].trim());
                break;
            default:
                throw new InvalidCommandException("Unknown command: " + name);
        }

        return new Command(name, args);
    }
}
