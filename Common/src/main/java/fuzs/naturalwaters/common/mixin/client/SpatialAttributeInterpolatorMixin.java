package fuzs.naturalwaters.common.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import fuzs.naturalwaters.common.client.attribute.BiomeEnvironmentAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.attribute.GaussianSampler;
import net.minecraft.world.attribute.SpatialAttributeInterpolator;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SpatialAttributeInterpolator.class)
abstract class SpatialAttributeInterpolatorMixin {
    @ModifyArg(method = "sampleBiomes",
               at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/world/attribute/GaussianSampler;sample(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/attribute/GaussianSampler$Accumulator;)V"))
    public GaussianSampler.Accumulator sampleBiomes(GaussianSampler.Accumulator accumulator,
                                                     @Local(argsOnly = true) BiomeResolver biomeResolver) {
        // Feed the partially overridden biome attribute maps into the vanilla interpolator.
        // This makes the vanilla biome layer blend them without any additional sampling.
        return (int quartX, int quartY, int quartZ, double weight) -> {
            Holder<Biome> biome = biomeResolver.getBiome(QuartPos.toBlock(quartX) + 2,
                    QuartPos.toBlock(quartY) + 2,
                    QuartPos.toBlock(quartZ) + 2);
            SpatialAttributeInterpolator.class.cast(this).accumulate(weight,
                    BiomeEnvironmentAttributes.get(biome));
        };
    }
}
