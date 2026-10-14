package net.yumin.soultotem;

import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "soultotem");
    public static final Supplier<AttachmentType<SoulStash>> SOUL_STASH = ATTACHMENTS.register("soul_stash", () -> AttachmentType.serializable(SoulStash::new).build());

    private ModAttachments() {
    }
}
