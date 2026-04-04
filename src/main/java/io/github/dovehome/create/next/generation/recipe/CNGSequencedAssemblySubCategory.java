package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import net.minecraft.client.gui.GuiGraphics;

public final class CNGSequencedAssemblySubCategory {
    private CNGSequencedAssemblySubCategory() {
    }

    public static class AssemblyDepot extends SequencedAssemblySubCategory {
        public AssemblyDepot() {
            super(25);
        }

        @Override
        public void draw(com.simibubi.create.content.processing.sequenced.SequencedRecipe<?> recipe,
                         GuiGraphics graphics, double mouseX, double mouseY, int index) {
        }
    }

    public static class AssemblyCrushing extends SequencedAssemblySubCategory {
        public AssemblyCrushing() {
            super(25);
        }

        @Override
        public void draw(com.simibubi.create.content.processing.sequenced.SequencedRecipe<?> recipe,
                         GuiGraphics graphics, double mouseX, double mouseY, int index) {
        }
    }

    public static class AssemblyFanProcessing extends SequencedAssemblySubCategory {
        public AssemblyFanProcessing() {
            super(25);
        }

        @Override
        public void draw(com.simibubi.create.content.processing.sequenced.SequencedRecipe<?> recipe,
                         GuiGraphics graphics, double mouseX, double mouseY, int index) {
        }
    }
}