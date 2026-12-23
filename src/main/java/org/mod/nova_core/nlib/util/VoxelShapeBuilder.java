package org.mod.nova_core.nlib.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

// Сборка VoxelShape из нескольких форм и кубоидов (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Builds a VoxelShape from several shapes and cuboids (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public final class VoxelShapeBuilder {
    private final List<VoxelShape> shapes = new ArrayList<>();

    private VoxelShapeBuilder() {}

    public static VoxelShapeBuilder builder() {
        return new VoxelShapeBuilder();
    }

    public static VoxelShapeBuilder fromShapes(VoxelShape... shapes) {
        VoxelShapeBuilder builder = new VoxelShapeBuilder();
        for (VoxelShape shape : shapes) {
            builder.shape(shape);
        }
        return builder;
    }

    public VoxelShapeBuilder shape(VoxelShape shape) {
        shapes.add(shape);
        return this;
    }

    // Координаты в пикселях 0..16, как в Block.box / Coordinates in pixels 0..16, like Block.box
    public VoxelShapeBuilder cuboid(double x1, double y1, double z1, double x2, double y2, double z2) {
        return shape(Block.box(x1, y1, z1, x2, y2, z2));
    }

    // Без форм возвращает пустую форму / With no shapes returns an empty shape
    public VoxelShape build() {
        if (shapes.isEmpty()) return Shapes.empty();
        return Shapes.or(shapes.get(0), shapes.subList(1, shapes.size()).toArray(new VoxelShape[0]));
    }
}