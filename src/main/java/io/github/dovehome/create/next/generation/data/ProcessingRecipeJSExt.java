package io.github.dovehome.create.next.generation.data;

/**
 * Interface for extended processing recipe heat conditions.
 * This is used by the mixin to add custom heat requirements.
 */
public interface ProcessingRecipeJSExt {

    void cng$collapseHeated();

    void cng$overloadHeated();

    void cng$hotHeated();

    void cng$gentlyHeated();

    void cng$ghostHeated();

    void cng$dragonBreathing();

    void cng$heatIncompatible();

}
