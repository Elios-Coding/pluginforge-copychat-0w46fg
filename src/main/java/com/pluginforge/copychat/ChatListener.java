package com.pluginforge.copychat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ChatListener implements Listener {

    /**
     * We use HIGHEST priority to ensure we are one of the last to modify the message,
     * but we don't use MONITOR because we want to actually change the renderer.
     * 
     * AsyncChatEvent is the modern Paper way to handle chat.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        /*
         * The renderer is responsible for how the message looks to viewers.
         * We wrap the existing message with our ClickEvent and HoverEvent.
         */
        event.renderer((source, sourceDisplayName, message, viewer) -> {
            // Convert the message component to plain text for the clipboard
            // This ensures that if the message has colors/decorations, the clipboard gets the raw text
            String plainText = PlainTextComponentSerializer.plainText().serialize(message);

            // Create the hover component
            Component hoverComponent = Component.text("§eClick to copy message.");

            // Apply the click and hover events to the message component
            Component clickableMessage = message
                    .clickEvent(ClickEvent.copyToClipboard(plainText))
                    .hoverEvent(HoverEvent.showText(hoverComponent));

            // Return the standard Paper chat format: <Player> Message
            // We use the components provided by the renderer arguments to maintain compatibility
            return Component.text()
                    .append(Component.text("<"))
                    .append(sourceDisplayName)
                    .append(Component.text("> "))
                    .append(clickableMessage)
                    .build();
        });
    }
}
