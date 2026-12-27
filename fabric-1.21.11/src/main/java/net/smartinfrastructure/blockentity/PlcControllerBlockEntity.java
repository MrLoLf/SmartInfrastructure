package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
        super(SmartInfrastructure.PLC_CONTROLLER_BE, pos, state);
    }

    public PlcProgram program() { return program; }

    public void setProgram(PlcProgram program) {
        this.program = program;
        this.engine.setProgram(program);
        markDirty();
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| program.isEmpty()) return;
        int input = world.getReceivedRedstonePower(pos.down());
        for (PlcNode node : program.nodes()) {
            if (node.type() == PlcNodeType.INPUT_REDSTONE) engine.setInput(node.id(), input);
        }
        int output = engine.evaluate();
        if (output != state.get(PlcControllerBlock.SIGNAL)) {
            BlockState updated = state.with(PlcControllerBlock.SIGNAL, output);
            world.setBlockState(pos, updated, 3);
        }
    }

    @Override
    protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        var list = view.getList("plc_program");
        for (PlcNode node : program.nodes()) {
            var c = list.add();
            c.putInt("id", node.id());
            c.putInt("type", node.type().ordinal());
            c.putInt("param", node.param());
            int[] inputs = node.inputs().stream().mapToInt(Integer::intValue).toArray();
            c.putIntArray("inputs", inputs);
        }
    }

    @Override
    protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        PlcProgram p = new PlcProgram();
        view.getOptionalListReadView("plc_program").ifPresent(listView -> {
            for (net.minecraft.storage.ReadView c : listView) {
                List<Integer> inputs = new ArrayList<>();
                for (int v : c.getOptionalIntArray("inputs").orElse(new int[0])) inputs.add(v);
                PlcNodeType type = PlcNodeType.values()[c.getInt("type", 0)];
                p.add(new PlcNode(c.getInt("id", 0), type, c.getInt("param", 0), inputs));
            }
        });
        setProgram(p);
    }
}
