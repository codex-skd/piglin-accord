package com.skd.piglinaccord.mixin.client;

import com.skd.piglinaccord.life.PiglinEmotes;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinModel.class)
public abstract class PiglinModelMixin<T extends Mob> extends PlayerModel<T> {

    private PiglinModelMixin(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/Mob;FFFFF)V", at = @At("TAIL"))
    private void piglinAccord$animate(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Piglin piglin)) {
            return;
        }
        if (PiglinEmotes.isShakingHead(piglin)) {
            this.head.zRot = 0.3F * Mth.sin(0.45F * ageInTicks);
            this.head.xRot = 0.4F;
        }
        if (piglin.isUsingItem() && piglin.getUseItem().getUseAnimation() == UseAnim.EAT) {
            HumanoidArm arm = piglin.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? piglin.getMainArm() : piglin.getMainArm().getOpposite();
            boolean right = arm == HumanoidArm.RIGHT;
            ModelPart armPart = right ? this.rightArm : this.leftArm;
            armPart.xRot = -1.3F;
            armPart.yRot = right ? -0.5F : 0.5F;
            armPart.zRot = Mth.cos(ageInTicks) * 0.1F;
            this.head.xRot = Mth.cos(ageInTicks) * 0.2F;
            this.head.yRot = 0.0F;
        }
        this.hat.copyFrom(this.head);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
    }
}
