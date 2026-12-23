package org.mod.nova_core.nlib.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

// Базовый сетевой пакет (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Base network message (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public abstract class Message<T extends Message<T>> {
    public abstract T read(FriendlyByteBuf buffer);

    public abstract void write(T message, FriendlyByteBuf buffer);

    public abstract void onMessage(T message, Supplier<NetworkEvent.Context> context);
}