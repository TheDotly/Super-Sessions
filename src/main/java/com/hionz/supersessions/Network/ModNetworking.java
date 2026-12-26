package com.hionz.supersessions.Network;

import com.hionz.supersessions.Client.SessionClientData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import static com.hionz.supersessions.SuperSessions.MODID;

@EventBusSubscriber(
        modid = MODID
)
public class ModNetworking {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(
                SessionDataPayload.TYPE,
                SessionDataPayload.STREAM_CODEC,
                (sessionDataPayload, iPayloadContext) -> {
                    iPayloadContext.enqueueWork(() -> SessionClientData.setSessionData(sessionDataPayload.session()));
                }
        );
    }
}
