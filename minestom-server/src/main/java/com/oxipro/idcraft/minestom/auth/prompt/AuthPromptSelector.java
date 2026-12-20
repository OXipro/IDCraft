package com.oxipro.idcraft.minestom.auth.prompt;

import com.oxipro.idcraft.api.auth.AuthFactor;
import com.oxipro.idcraft.minestom.auth.prompt.prompts.CommandAuthPrompt;
import com.oxipro.idcraft.minestom.auth.prompt.prompts.DialogAuthPrompt;
import net.kyori.adventure.text.Component;
import net.minestom.server.entity.Player;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AuthPromptSelector implements IAuthPrompt {

    private final AuthPromptConfig config;
    private final DialogAuthPrompt dialogPrompt;
    private final CommandAuthPrompt commandPrompt;

    public AuthPromptSelector(
            AuthPromptConfig config,
            DialogAuthPrompt dialogPrompt,
            CommandAuthPrompt commandPrompt
    ) {
        this.config = config;
        this.dialogPrompt = dialogPrompt;
        this.commandPrompt = commandPrompt;
    }

    private IAuthPrompt select(Player player) {
        AuthPromptConfig.PromptType type = config.getPromptType();
        if (type == AuthPromptConfig.PromptType.COMMAND) {
            return commandPrompt;
        }
        if (type == AuthPromptConfig.PromptType.DIALOG) {
            return dialogPrompt;
        }
        // AUTO
        try {
            int protocol = player.getPlayerConnection().getProtocolVersion();
            if (protocol >= AuthPromptConfig.MIN_DIALOG_PROTOCOL) {
                return dialogPrompt;
            }
            return commandPrompt;
        } catch (Exception e) {
            return commandPrompt;
        }
    }

    @Override
    public void requestLogin(Player player, Consumer<LoginSubmission> onSubmit) {
        select(player).requestLogin(player, onSubmit, false);
    }

    @Override
    public void requestLogin(Player player, Consumer<LoginSubmission> onSubmit, boolean needTotp) {
        select(player).requestLogin(player, onSubmit, needTotp);
    }

    @Override
    public void requestRegister(
            Player player,
            Consumer<RegisterSubmission> onSubmit,
            Map<AuthFactor, Consumer<String>> factorSetupHandlers
    ) {
        select(player).requestRegister(player, onSubmit, factorSetupHandlers);
    }

    @Override
    public void requestFactorSetup(Player player, AuthFactor factor, Consumer<String> onSubmit) {
        select(player).requestFactorSetup(player, factor, onSubmit);
    }

    @Override
    public void markFactorCompleted(Player player, AuthFactor factor) {
        select(player).markFactorCompleted(player, factor);
    }

    @Override
    public void notifyError(Player player, Component message) {
        select(player).notifyError(player, message);
    }

    @Override
    public void notifyInfo(Player player, Component message) {
        select(player).notifyInfo(player, message);
    }

    @Override
    public void requestAccountHub(
            Player player,
            Map<AuthFactor, Boolean> factors,
            Consumer<AuthFactor> onOpen,
            Runnable onDone
    ) {
        select(player).requestAccountHub(player, factors, onOpen, onDone);
    }

    @Override
    public void requestAccountHub(
            Player player,
            Map<AuthFactor, Boolean> factors,
            Consumer<AuthFactor> onOpen,
            Runnable onDone,
            Boolean sessionsEnabled,
            Consumer<Boolean> onToggleSessions
    ) {
        select(player).requestAccountHub(player, factors, onOpen, onDone, sessionsEnabled, onToggleSessions);
    }

    @Override
    public void requestPasswordChange(
            Player player,
            boolean requireCurrent,
            boolean createAccount,
            Consumer<PasswordChangeSubmission> onSubmit,
            Runnable onBack
    ) {
        select(player).requestPasswordChange(player, requireCurrent, createAccount, onSubmit, onBack);
    }

    @Override
    public void requestFactorEdit(
            Player player,
            AuthFactor factor,
            boolean enrolled,
            boolean requireCurrent,
            BiConsumer<String, String> onSave,
            Consumer<String> onRemove,
            Runnable onBack
    ) {
        select(player).requestFactorEdit(player, factor, enrolled, requireCurrent, onSave, onRemove, onBack);
    }

    @Override
    public void reset(Player player) {
        dialogPrompt.reset(player);
        commandPrompt.reset(player);
    }
}
