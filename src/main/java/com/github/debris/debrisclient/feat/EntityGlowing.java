package com.github.debris.debrisclient.feat;

import com.github.debris.debrisclient.ModReference;
import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.unsafe.mod.*;
import com.github.debris.debrisclient.util.AccessorUtil;
import com.github.debris.debrisclient.util.EntityType;
import com.github.debris.debrisclient.util.IdentifierFilter;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityElderGuardian;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.VillagerRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class EntityGlowing {
    private static final List<Predicate<Entity>> ENTRIES = new ArrayList<>();

    private static IdentifierFilter ListFilter = IdentifierFilter.compile(DCConfig.GlowEntityList.getStrings());

    private static final ResourceLocation PROFESSION_LIBRARIAN = new ResourceLocation("minecraft", "librarian");

    public static void onListChange(ConfigStringList list) {
        ListFilter = IdentifierFilter.compile(list.getStrings());
    }

    public static boolean shouldGlow(Entity entity) {
        if (!DCConfig.EnableEntityGlowing.getBooleanValue()) return false;
        if (DCConfig.AllEntitiesGlowing.getBooleanValue()) return true;
        return ENTRIES.stream().anyMatch(x -> x.test(entity));
    }

    private static boolean isInList(Entity entity) {
        ResourceLocation type = EntityType.getType(entity);
        if (type == null) return false;
        return ListFilter.matches(type);
    }

    private static boolean isLibrarian(Entity entity) {
        if (entity instanceof EntityVillager) {
            EntityVillager entityVillager = (EntityVillager) entity;
            VillagerRegistry.VillagerProfession profession = entityVillager.getProfessionForge();
            if (!PROFESSION_LIBRARIAN.equals(profession.getRegistryName())) return false;

            Entity serverEntity = DataSync.getServerEntity(entity);
            if (serverEntity != null) {
                if (AccessorUtil.getCareerId(((EntityVillager) serverEntity)) == 1) return true;// only librarian
            }

            return true;// also cartographer
        }
        return false;
    }

    private static boolean isDesiredItem(Entity entity) {
        return entity instanceof EntityItem && DesiredItem.matches(((EntityItem) entity).getItem());
    }

    private static void register(ConfigBoolean config, Predicate<Entity> predicate) {
        register(entity -> config.getBooleanValue() && predicate.test(entity));
    }

    private static void register(ConfigBoolean config, String modId, Predicate<Entity> predicate) {
        register(entity -> config.getBooleanValue() && ModReference.hasMod(modId) && predicate.test(entity));
    }

    private static void register(Predicate<Entity> predicate) {
        ENTRIES.add(predicate);
    }

    static {
        register(EntityGlowing::isInList);
        register(DCConfig.LibrarianGlowing, EntityGlowing::isLibrarian);
        register(DCConfig.ItemGlowing, EntityGlowing::isDesiredItem);
        register(DCConfig.ElderGuardianGlowing, entity -> entity instanceof EntityElderGuardian);
        register(DCConfig.BossGlowing, ModReference.LYCANITES_MOBS, LycanitesmobsAccess::isBoss);
        register(DCConfig.DragonGlowing, ModReference.ICE_AND_FIRE, IceAndFireAccess::isDragon);
        register(DCConfig.SeaSerpentGlowing, ModReference.ICE_AND_FIRE, IceAndFireAccess::isSeaSerpent);
        register(DCConfig.GoldenWyrmGlowing, ModReference.DEFILED_LANDS, DefiledLandAccess::isGoldenWyrm);
        register(DCConfig.PixieGlowingFF, ModReference.FAMILIAR_FAUNA, FamiliarFaunaAccess::isPixie);
        register(DCConfig.PixieGlowingIAF, ModReference.ICE_AND_FIRE, IceAndFireAccess::isPixie);
        register(DCConfig.StoneLingGlowing, ModReference.QUARK, QuarkAccess::isStoneLing);
        register(DCConfig.SpectreGlowing, ModReference.CHARM, CharmAccess::isSpectre);
        register(DCConfig.BlightMobGlowing, ModReference.SCALING_HEALTH, ScalingHealthAccess::isBlight);
        register(DCConfig.MimicGlowing, ModReference.ARTIFACTS, entity -> EntityType.matches(entity, EntityType.MIMIC));
        register(DCConfig.ParasitesGlowing, ModReference.SRPARASITES, entity -> EntityType.matchesNamespace(entity, ModReference.SRPARASITES));
    }
}
