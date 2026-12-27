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
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        var list = output.childrenList("plc_program");
        for (PlcNode node : program.nodes()) {
            var c = list.addChild();
            c.putInt("id", node.id());
            c.putInt("type", node.type().ordinal());
            c.putInt("param", node.param());
            int[] inputs = node.inputs().stream().mapToInt(Integer::intValue).toArray();
            c.putIntArray("inputs", inputs);
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        PlcProgram p = new PlcProgram();
        for (var child : input.childrenListOrEmpty("plc_program").stream().toList()) {
            List<Integer> inputs = new ArrayList<>();
            for (int v : child.getIntArray("inputs").orElse(new int[0])) inputs.add(v);
            PlcNodeType type = PlcNodeType.values()[child.getIntOr("type", 0)];
            p.add(new PlcNode(child.getIntOr("id", 0), type, child.getIntOr("param", 0), inputs));
        }
        setProgram(p);
    }
}
