package io.github.dovehome.create.next.generation.data;

/**
 * Interface for extended processing recipe heat conditions.
 * This is used by the mixin to add custom heat requirements.
 */
public interface ProcessingRecipeJSExt {

    void collapsed();

    void overloaded();

    void hotHeated();

    void gentlyHeated();

    void ghostHeated();

    void dragonBreathing();

    void heatOnly();

    default void cng$collapseHeated() {
        collapsed();
    }

    default void cng$overloadHeated() {
        overloaded();
    }

    default void cng$hotHeated() {
        hotHeated();
    }

    default void cng$gentlyHeated() {
        gentlyHeated();
    }

    default void cng$ghostHeated() {
        ghostHeated();
    }

    default void cng$dragonBreathing() {
        dragonBreathing();
    }

    default void cng$heatIncompatible() {
        heatOnly();
    }

}
