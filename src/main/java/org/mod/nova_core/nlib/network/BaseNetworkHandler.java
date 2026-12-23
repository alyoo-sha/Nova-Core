package org.mod.nova_core.nlib.network;

import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.HandshakeHandler;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.mod.nova_core.nlib.network.message.LoginMessage;
import org.mod.nova_core.nlib.network.message.Message;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

// Обёртка над SimpleChannel: id пакетов выдаются по порядку регистрации
// Регистрируйте пакеты в одном и том же порядке на клиенте и сервере
// SimpleChannel wrapper: message ids are assigned in registration order
// Register messages in the same order on the client and the server
public class BaseNetworkHandler {
    private static final String PROTOCOL_VERSION = "1.0";

    private final SimpleChannel channel;
    private int nextId = 0;

    public BaseNetworkHandler(ResourceLocation id) {
        this.channel = NetworkRegistry.newSimpleChannel(id, () -> PROTOCOL_VERSION, version -> true, version -> true);
    }

    public SimpleChannel getChannel() {
        return channel;
    }

    public <T extends Message<T>> void register(Class<T> clazz, Message<T> message) {
        channel.messageBuilder(clazz, nextId++)
                .encoder(message::write)
                .decoder(message::read)
                .consumerMainThread(message::onMessage)
                .add();
    }

    public <T extends LoginMessage<T>> void register(Class<T> clazz, LoginMessage<T> message) {
        channel.messageBuilder(clazz, nextId++)
                .encoder(message::write)
                .decoder(message::read)
                .consumerMainThread((loginMessage, context) -> {
                    BiConsumer<T, Supplier<NetworkEvent.Context>> handler;
                    if (context.get().getDirection().getReceptionSide().isServer()) {
                        handler = HandshakeHandler.indexFirst((handshake, msg, ctx) -> message.onMessage(msg, ctx));
                    } else {
                        handler = message::onMessage;
                    }
                    handler.accept(loginMessage, context);
                })
                .loginIndex(LoginMessage::getLoginIndex, LoginMessage::setLoginIndex)
                .markAsLoginPacket()
                .add();
    }

    // С ограничением направления: пакет, пришедший не с той стороны, Forge отбросит
// With a direction restriction: a packet arriving from the wrong side is dropped by Forge
    public <T extends Message<T>> void register(Class<T> clazz, Message<T> message, NetworkDirection direction) {
        channel.messageBuilder(clazz, nextId++, direction)
                .encoder(message::write)
                .decoder(message::read)
                .consumerMainThread(message::onMessage)
                .add();
    }

    public <M> void sendToServer(M message) {
        channel.sendToServer(message);
    }

    public <M> void sendTo(M message, Connection connection, NetworkDirection direction) {
        channel.sendTo(message, connection, direction);
    }

    public <M> void send(PacketDistributor.PacketTarget target, M message) {
        channel.send(target, message);
    }

    public <M> void reply(M message, NetworkEvent.Context context) {
        channel.reply(message, context);
    }
}