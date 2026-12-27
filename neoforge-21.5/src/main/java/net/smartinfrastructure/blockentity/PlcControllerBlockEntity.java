package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.PlcControllerBlock;
import net.smartinfrastructure.plc.PlcLogicEngine;
import net.smartinfrastructure.plc.PlcNode;
import net.smartinfrastructure.plc.PlcNodeType;
import net.smartinfrastructure.plc.PlcProgram;

import java.util.ArrayList;
import java.util.List;

public class PlcControllerBlockEntity extends BlockEntity implements TickableBlockEntity {
    private PlcProgram program = new PlcProgram();
    private PlcLogicEngine engine = new PlcLogicEngine(program);

    public PlcControllerBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.PLC_CONTROLLER_BE.get(), pos, state);
    }

    public PlcProgram program() { return program; }

    public void setProgram(PlcProgram program) {
        this.program = program;
        this.engine.setProgram(program);
        setChanged();
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || program.isEmpty()) return;
        int input = RedstoneHelper.getReceivedRedstonePower(level, pos.below());
        for (PlcNode node : program.nodes()) {
            if (node.type() == PlcNodeType.INPUT_REDSTONE) engine.setInput(node.id(), input);
        }
        int output = engine.evaluate();
        if (output != state.getValue(PlcControllerBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(PlcControllerBlock.SIGNAL, output), 3);
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ListTag list = new ListTag();
        for (PlcNode node : program.nodes()) {
            CompoundTag c = new CompoundTag();
            c.putInt("id", node.id());
            c.putInt("type", node.type().ordinal());
            c.putInt("param", node.param());
            int[] inputs = node.inputs().stream().mapToInt(Integer::intValue).toArray();
            c.putIntArray("inputs", inputs);
            list.add(c);
        }
        tag.put("plc_program", list);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        PlcProgram p = new PlcProgram();
        if (tag.contains("plc_program")) {
            ListTag list = tag.getList("plc_program").orElse(new ListTag());
            for (int i = 0; i < list.size(); i++) {
                CompoundTag c = list.getCompound(i).orElse(new CompoundTag());
                List<Integer> inputs = new ArrayList<>();
                for (int v : c.getIntArray("inputs").orElse(new int[0])) inputs.add(v);
                PlcNodeType type = PlcNodeType.values()[c.getInt("type").orElse(0)];
                p.add(new PlcNode(c.getInt("id").orElse(0), type, c.getInt("param").orElse(0), inputs));
            }
        }
        setProgram(p);
    }
}
