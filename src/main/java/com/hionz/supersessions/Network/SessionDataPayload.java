package com.hionz.supersessions.Network;

import com.hionz.supersessions.Common.Session;
import com.hionz.supersessions.Common.SessionData;
import com.hionz.supersessions.Types.SessionState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

// this is inneficient the better option is to just send a end time code and get the
// users own computer to count down rather than forcing the server to send its state to the client
// but such is joshs tire brain doenst want to do it

public record SessionDataPayload(
        SessionData session
) implements CustomPacketPayload {

    public static final Type<SessionDataPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    "super_session", "sessions_data"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, SessionData> SESSION_CODEC =
            new StreamCodec<>() {
                @Override
                public SessionData decode(RegistryFriendlyByteBuf buffer) {
                    SessionData session = new SessionData();
                    session.hasSession = buffer.readBoolean();
                    session.session_id = buffer.readVarInt();
                    session.sessionState = buffer.readEnum(SessionState.class);
                    session.session_timer = buffer.readUtf();
                    session.overtime_timer = buffer.readUtf();
                    session.end_timer = buffer.readUtf();
                    session.break_timer = buffer.readUtf();

                    session.overtime_inf = buffer.readBoolean();
                    session.session_inf = buffer.readBoolean();

                    return session;
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buffer, SessionData data) {
                    buffer.writeBoolean(data.hasSession);
                    buffer.writeVarInt(data.session_id);
                    buffer.writeEnum(data.sessionState);
                    buffer.writeUtf(data.session_timer);
                    buffer.writeUtf(data.overtime_timer);
                    buffer.writeUtf(data.end_timer);
                    buffer.writeUtf(data.break_timer);
                    buffer.writeBoolean(data.overtime_inf);
                    buffer.writeBoolean(data.session_inf);
                }
            };

    public static final StreamCodec<RegistryFriendlyByteBuf, SessionDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    SESSION_CODEC,
                    SessionDataPayload::session,
                    SessionDataPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
