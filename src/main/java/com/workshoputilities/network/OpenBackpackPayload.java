package com.workshoputilities.network;

import com.workshoputilities.WorkshopUtilitiesMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client -> server: pemain menekan tombol "buka backpack yang dipakai" (tanpa data tambahan). */
public record OpenBackpackPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<OpenBackpackPayload> ID =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "open_backpack"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenBackpackPayload> CODEC =
			StreamCodec.unit(new OpenBackpackPayload());

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
