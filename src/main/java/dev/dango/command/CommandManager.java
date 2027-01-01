package dev.dango.command;

import dev.dango.DangoClient;
import dev.dango.i18n.Lang;
import dev.dango.util.Chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 聊天命令注册表与分发器。
 */
public final class CommandManager {
    public static final String PREFIX = ".";

    private static final CommandManager INSTANCE = new CommandManager();

    private final Map<String, Command> byName = new LinkedHashMap<>();
    private final List<Command> commands = new ArrayList<>();

    private CommandManager() {
    }

    public static CommandManager get() {
        return INSTANCE;
    }

    public void register(Command command) {
        commands.add(command);
        if (byName.containsKey(command.id)) {
            throw new IllegalArgumentException("Duplicate command: " + command.id);
        }
        byName.put(command.id, command);
        for (String alias : command.aliases) {
            byName.putIfAbsent(alias, command);
        }
    }

    public Command get(String name) {
        return byName.get(name.toLowerCase(Locale.ROOT));
    }

    public Collection<Command> all() {
        return Collections.unmodifiableList(commands);
    }

    /**
     * 尝试把一条聊天消息当作命令执行。
     *
     * @return 若消息以命令前缀开头并已被客户端处理（无论成功与否）返回 true，调用方应取消发送。
     */
    public boolean dispatch(String rawMessage) {
        if (rawMessage == null || !rawMessage.startsWith(PREFIX)) return false;

        String body = rawMessage.substring(PREFIX.length()).trim();
        if (body.isEmpty()) return true;

        String[] parts = body.split("\\s+");
        Command command = byName.get(parts[0].toLowerCase(Locale.ROOT));
        if (command == null) {
            Chat.errorKey("dango.command.unknown", parts[0]);
            return true;
        }
        try {
            command.run(new CommandContext(Arrays.copyOfRange(parts, 1, parts.length)));
        } catch (Exception e) {
            DangoClient.LOG.error("Command '{}' failed", command.id, e);
            Chat.errorKey("dango.command.failed", command.id, e.toString());
        }
        return true;
    }

    public String usageLine(Command command) {
        String args = command.usageArgs();
        return PREFIX + command.id + (args.isEmpty() ? "" : " " + args);
    }
}
