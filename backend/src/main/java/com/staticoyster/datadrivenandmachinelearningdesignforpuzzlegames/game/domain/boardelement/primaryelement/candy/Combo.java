package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Combo {

    private final List<CandyName> combo;

    // A private constructor so that a Combo object can not be newed:
    private Combo(List<CandyName> combo) {
        if (combo == null || combo.size() != 2) {
            throw new IllegalArgumentException("A combo must contain exactly 2 special candies.");
        }
        // Ensure canonical ordering (e.g., [STRIPED, WRAPPED] not [WRAPPED, STRIPED]):
        this.combo =
                combo.stream().sorted(Comparator.comparing(CandyName::name)).collect(Collectors.toList());
    }

    // Combo object can only be created by this static factory method:
    public static Combo combineCombo(CandyName candy1, CandyName candy2) {
        List<CandyName> specialCandies = new ArrayList<>();
        if (candy1.getBoardElement().contains("SPECIAL")
                && !candy1.getBoardElement().contains("LUCKY")) {
            specialCandies.add(candy1);
        }
        if (candy2.getBoardElement().contains("SPECIAL")
                && !candy2.getBoardElement().contains("LUCKY")) {
            specialCandies.add(candy2);
        }
        return new Combo(specialCandies);
    }

    public List<CandyName> getCombo() {
        return combo;
    }

    @Override
    public String toString() {
        String comboBoardElement =
                combo.stream().map(CandyName::getBoardElement).collect(Collectors.joining(", ", "[", "]"));
        return "Combo{" + "combo=" + comboBoardElement + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Combo that = (Combo) object;
        return Objects.equals(combo, that.combo);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(combo);
    }
}
