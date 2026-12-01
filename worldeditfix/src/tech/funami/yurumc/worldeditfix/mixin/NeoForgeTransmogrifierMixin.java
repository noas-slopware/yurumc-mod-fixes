package tech.funami.yurumc.worldeditfix.mixin;

import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.neoforge.internal.NeoForgeTransmogrifier;
import com.sk89q.worldedit.registry.state.DirectionalProperty;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * WorldEdit's PROPERTY_CACHE is a Guava cache keyed by Property.equals(), which compares name, value class and values
 * but not the property's own class. DirectionProperty extends EnumProperty&lt;Direction&gt;, so a plain
 * EnumProperty&lt;Direction&gt; "facing" (Loconautics' FluidHatchBlock) equals a DirectionProperty "facing" with the same
 * values and gets whichever conversion was cached first. Values are then converted by the Minecraft property's class,
 * which disagrees with the cached WorldEdit property. Direction and enum properties are converted per instance here.
 */
@Mixin(value = NeoForgeTransmogrifier.class, remap = false)
public abstract class NeoForgeTransmogrifierMixin {
    @Unique
    private static final Map<Property<?>, com.sk89q.worldedit.registry.state.Property<?>> yurumc$byInstance =
            Collections.synchronizedMap(new IdentityHashMap<>());

    @Inject(method = "transmogToWorldEditProperty", at = @At("HEAD"), cancellable = true)
    private static void yurumc$convertByInstance(Property<?> property,
            CallbackInfoReturnable<com.sk89q.worldedit.registry.state.Property<?>> cir) {
        if (property instanceof EnumProperty<?>) {  // DirectionProperty included
            cir.setReturnValue(yurumc$byInstance.computeIfAbsent(property, NeoForgeTransmogrifierMixin::yurumc$convert));
        }
    }

    @Unique
    private static com.sk89q.worldedit.registry.state.Property<?> yurumc$convert(Property<?> property) {
        if (property instanceof DirectionProperty direction) {
            return new DirectionalProperty(property.getName(), direction.getPossibleValues().stream()
                    .map(NeoForgeAdapter::adaptEnumFacing).collect(Collectors.toList()));
        }
        return new com.sk89q.worldedit.registry.state.EnumProperty(property.getName(), property.getPossibleValues().stream()
                .map(v -> ((StringRepresentable) v).getSerializedName()).collect(Collectors.toList()));
    }
}
