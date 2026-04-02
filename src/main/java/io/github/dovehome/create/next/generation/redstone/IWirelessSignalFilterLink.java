package io.github.dovehome.create.next.generation.redstone;

public interface IWirelessSignalFilterLink {
    boolean cng$hasWirelessSignalFilter();

    void cng$installWirelessSignalFilter();

    int cng$getRequiredSignalStrength();

    void cng$setRequiredSignalStrength(int signalStrength);
}