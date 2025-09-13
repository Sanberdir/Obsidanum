package net.rezolv.obsidanum.block.custom.azure_obsidian_door;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.rezolv.obsidanum.block.custom.multiblock_provider.MultiblockHandler;
import net.rezolv.obsidanum.block.custom.multiblock_provider.RotatingMultiblock;
import net.rezolv.obsidanum.block.entity.AzureObsidianDoorEntity;
import net.rezolv.obsidanum.item.ItemsObs;
import net.rezolv.obsidanum.sound.SoundsObs;


public class AzureObsidianDoor extends RotatingMultiblock implements EntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty OPEN = BooleanProperty.create("open");


    public AzureObsidianDoor(Properties pProperties) {
        super(MultiblockHandler.MULTIBLOCK_3X3X1, RotatingMultiblock.createMultiblockShapeBuilder(MultiblockHandler.MULTIBLOCK_3X3X1, SHAPE), pProperties);
        this.registerDefaultState(this.multiblockHandler.getCenterState(this.stateDefinition.any()
                .setValue(WATERLOGGED, false)
                .setValue(ACTIVE,false)
                .setValue(OPEN,false)
                .setValue(FACING, Direction.NORTH)));
    }
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(OPEN)) {
            return Shapes.empty();
        }
        return super.getCollisionShape(state, level, pos, context);
    }
    @Override
    protected void createMultiblockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        super.createMultiblockStateDefinition(pBuilder.add(ACTIVE).add(OPEN));
    }
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    private final java.util.Map<BlockPos, Long> lastUseTime = new java.util.WeakHashMap<>();

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS; // мгновенный визуальный отклик на клиенте
        }

        final BlockPos center = this.multiblockHandler.getCenterPos(pos, state, state.getValue(FACING));
        final Direction facing = state.getValue(FACING);

        long currentTime = level.getGameTime();
        Long lastTime = lastUseTime.get(center); // теперь храним время для центра
        if (lastTime != null && currentTime - lastTime < 100) { // 2000 тиков = 100 секунд
            return InteractionResult.PASS; // слишком рано, игнорируем клик
        }
        lastUseTime.put(center, currentTime); // обновляем время последнего использования

        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        boolean hasKey = mainHand.getItem() == ItemsObs.OBSIDIAN_KEY.get() || offHand.getItem() == ItemsObs.OBSIDIAN_KEY.get();

        // Активация блока с ключом (если ещё не активен)
        if (!state.getValue(ACTIVE) && hasKey) {
            this.multiblockHandler.iterateIndices(index -> {
                BlockPos p = center.offset(MultiblockHandler.indexToOffset(index, facing));
                BlockState existing = level.getBlockState(p);
                if (existing.is(this)) {
                    level.setBlock(p, existing.setValue(ACTIVE, true), 3);
                }
            });

            if (!player.isCreative()) {
                if (mainHand.getItem() == ItemsObs.OBSIDIAN_KEY.get()) mainHand.shrink(1);
                else offHand.shrink(1);
            }

            level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        // Открытие/закрытие двери
        if (state.getValue(ACTIVE) && !hasKey) {
            final boolean isOpen = state.getValue(OPEN);

            this.multiblockHandler.iterateIndices(index -> {
                BlockPos p = center.offset(MultiblockHandler.indexToOffset(index, facing));
                BlockState existing = level.getBlockState(p);
                if (existing.is(this)) {
                    level.setBlock(p, existing.setValue(OPEN, !isOpen), 3);
                }
            });

            level.playSound(null, center,
                    isOpen ? SoundsObs.CLOSE_OBSIDIAN_DOOR.get() : SoundsObs.OPEN_OBSIDIAN_DOOR.get(),
                    SoundSource.BLOCKS, 2.0F, 1.0F);

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        // зеркалим через поворот, привязанный к mirror
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    public static final VoxelShape[][][] SHAPE = new VoxelShape[][][] {
            // height = 0 (основание)
            {
                    // width = 0 (левая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2 (передний блок)
                    },
                    // width = 1 (центральная сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    },
                    // width = 2 (правая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    }
            },
            {
                    // width = 0 (левая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2 (передний блок)
                    },
                    // width = 1 (центральная сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    },
                    // width = 2 (правая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    }
            },
            {
                    // width = 0 (левая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2 (передний блок)
                    },
                    // width = 1 (центральная сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    },
                    // width = 2 (правая сторона)
                    {
                            box(0, 0, 0, 16, 16, 16)   // depth = 2
                    }
            }
    };
    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.INVISIBLE;
    }
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AzureObsidianDoorEntity(pos, state);
    }
}