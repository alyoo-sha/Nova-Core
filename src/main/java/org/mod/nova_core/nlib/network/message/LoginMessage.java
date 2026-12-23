package org.mod.nova_core.nlib.network.message;

import java.util.function.IntSupplier;

// Пакет этапа входа в мир (handshake) / Login-phase (handshake) message
public abstract class LoginMessage<T extends Message<T>> extends Message<T> implements IntSupplier {
    private int loginIndex;

    @Override
    public int getAsInt() {
        return loginIndex;
    }

    public int getLoginIndex() {
        return loginIndex;
    }

    public void setLoginIndex(int loginIndex) {
        this.loginIndex = loginIndex;
    }
}