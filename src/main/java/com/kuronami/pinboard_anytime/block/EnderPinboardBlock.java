package com.kuronami.pinboard_anytime.block;

import com.kuronami.pinboard_anytime.SharedNotesData;
import com.kuronami.pinboard_anytime.network.OpenEnderPinboardScreenPayload;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-shared variant of {@link PinboardBlock}. Every Ender Pinboard on the server shows the
 * same {@link SharedNotesData} pool, so it needs no block entity. Geometry, wall-mount placement,
 * empty collision and pop-off behaviour mirror the regular pinboard.
 */
public class EnderPinboardBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final MapCodec<EnderPinboardBlock> CODEC = simpleCodec(EnderPinboardBlock::new);

    private static final VoxelShape SHAPE_SOUTH = Block.box(2, 1, 0, 14, 15, 2);
    private static final VoxelShape SHAPE_NORTH = Block.box(2, 1, 14, 14, 15, 16);
    private static final VoxelShape SHAPE_WEST  = Block.box(14, 1, 2, 16, 15, 14);
    private static final VoxelShape SHAPE_EAST  = Block.box(0, 1, 2, 2, 15, 14);

    public EnderPinboardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        for (Direction facing : candidateFacings(ctx)) {
            BlockState state = defaultBlockState().setValue(FACING, facing);
            if (state.canSurvive(ctx.getLevel(), ctx.getClickedPos())) {
                return state;
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos behind = pos.relative(facing.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case NORTH -> SHAPE_NORTH;
            case WEST  -> SHAPE_WEST;
            case EAST  -> SHAPE_EAST;
            default    -> SHAPE_SOUTH;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("block.pinboard_anytime.ender_pinboard.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer sp) {
            MinecraftServer server = sp.server;
            if (server != null) {
                SharedNotesData data = SharedNotesData.get(server);
                PacketDistributor.sendToPlayer(sp,
                        new OpenEnderPinboardScreenPayload(new ArrayList<>(data.getNotes())));
                // Opening counts as "seen": resets this player's login new-note count.
                data.markSeen(sp.getUUID(), System.currentTimeMillis());
            }
        }
        return InteractionResult.CONSUME;
    }

    private static List<Direction> candidateFacings(BlockPlaceContext ctx) {
        List<Direction> out = new ArrayList<>();
        Direction clicked = ctx.getClickedFace();
        if (clicked.getAxis().isHorizontal()) {
            out.add(clicked);
        }
        Direction look = ctx.getHorizontalDirection().getOpposite();
        if (!out.contains(look)) {
            out.add(look);
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (!out.contains(d)) {
                out.add(d);
            }
        }
        return out;
    }
}
