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
        if (world.isClient || program.isEmpty()) return;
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
    public void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        NbtList list = new NbtList();
        for (PlcNode node : program.nodes()) {
            NbtCompound c = new NbtCompound();
            c.putInt("id", node.id());
            c.putInt("type", node.type().ordinal());
            c.putInt("param", node.param());
            int[] inputs = node.inputs().stream().mapToInt(Integer::intValue).toArray();
            c.putIntArray("inputs", inputs);
            list.add(c);
        }
        nbt.put("plc_program", list);
    }

    @Override
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        PlcProgram p = new PlcProgram();
        if (nbt.contains("plc_program")) {
            NbtList list = nbt.getList("plc_program").orElse(new NbtList());
            for (int i = 0; i < list.size(); i++) {
                NbtCompound c = list.getCompound(i).orElse(new NbtCompound());
                List<Integer> inputs = new ArrayList<>();
                for (int v : c.getIntArray("inputs").orElse(new int[0])) inputs.add(v);
                PlcNodeType type = PlcNodeType.values()[c.getInt("type").orElse(0)];
                p.add(new PlcNode(c.getInt("id").orElse(0), type, c.getInt("param").orElse(0), inputs));
            }
        }
        setProgram(p);
    }
}
