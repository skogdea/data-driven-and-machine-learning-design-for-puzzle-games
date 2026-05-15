package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample;

public enum Sampling {
    QUARTER(0.25),
    HALF(0.5),
    THREE_QUARTER(0.75);

    private final double sampling;

    // A constructor which is package private:
    Sampling(double sampling) {
        this.sampling = sampling;
    }

    public double getSampling() {
        return sampling;
    }
}
