package com.skd.piglinaccord.registry;

import com.skd.piglinaccord.PiglinAccord;
import com.skd.piglinaccord.data.PiglinAgeData;
import com.skd.piglinaccord.data.PiglinEmoteData;
import com.skd.piglinaccord.data.PiglinGreedData;
import com.skd.piglinaccord.data.PiglinReputationData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PiglinAccord.MOD_ID);

    public static final Supplier<AttachmentType<PiglinAgeData>> PIGLIN_AGE =
            ATTACHMENT_TYPES.register("piglin_age", () -> AttachmentType.serializable(PiglinAgeData::new).build());

    public static final Supplier<AttachmentType<PiglinGreedData>> PIGLIN_GREED =
            ATTACHMENT_TYPES.register("piglin_greed", () -> AttachmentType.serializable(PiglinGreedData::new).build());

    public static final Supplier<AttachmentType<PiglinReputationData>> PIGLIN_REPUTATION =
            ATTACHMENT_TYPES.register("piglin_reputation", () -> AttachmentType.serializable(PiglinReputationData::new).build());

    public static final Supplier<AttachmentType<PiglinEmoteData>> PIGLIN_EMOTE =
            ATTACHMENT_TYPES.register("piglin_emote", () -> AttachmentType.builder(PiglinEmoteData::new).build());

    private ModAttachments() {
    }
}
