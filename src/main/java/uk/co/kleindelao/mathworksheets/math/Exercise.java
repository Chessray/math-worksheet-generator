package uk.co.kleindelao.mathworksheets.math;

import static java.util.Objects.requireNonNull;
import static uk.co.kleindelao.mathworksheets.math.Operator.TO_THE_POWER_OF;

import org.openpdf.text.Cell;
import org.openpdf.text.Chunk;
import org.openpdf.text.Font;
import org.openpdf.text.Paragraph;

public record Exercise<L extends Number, R extends Number>(int index, L firstOperand, R secondOperand, Operator operator) {
  private static final String ANSWER_SPACE = "\n\n\n\n";

  public Exercise {
    requireNonNull(operator);
  }

  private String toPureOperationString() {
    if (operator == TO_THE_POWER_OF) {
      return String.format("%s%s", firstOperand, superscriptedSecondOperand());
    } else {
    return String.format("%s %s %s", firstOperand, operator.textualRepresentation, secondOperand);
    }
  }

  private String superscriptedSecondOperand() {
    final var superscriptBuilder = new StringBuilder();
    appendSuperscriptedMinusIfSecondOperandIsNegative(superscriptBuilder);
    appendSecondOperandSuperscriptedDigits(superscriptBuilder);
    return superscriptBuilder.toString();
  }

  private void appendSecondOperandSuperscriptedDigits(final StringBuilder superscriptBuilder) {
    for (char digit: String.valueOf(Math.abs(secondOperand.intValue())).toCharArray()) {
      superscriptBuilder.append(superscriptedChar(digit));
    }
  }

  private void appendSuperscriptedMinusIfSecondOperandIsNegative(final StringBuilder superscriptBuilder) {
    if (secondOperand.intValue() < 0) {
      superscriptBuilder.append('\u207b');
    }
  }

  private char superscriptedChar(final char digit) {
    return switch (digit) {
      case '1' -> '\u00b9';
      case '2' -> '\u00b2';
      case '3' -> '\u00b3';
      default -> (char) ('\u2070' + digit - '0');
    };
  }

  private void printOperation() {
    System.out.printf("%s.) %s %s %s%n", index, firstOperand, operator.textualRepresentation,
        secondOperand);
  }

  @Override
  public String toString() {
    printOperation();
    return String.format("%d.) %s", index, toPureOperationString()) + ANSWER_SPACE;
  }

  public Cell toCell() {
    if (operator != TO_THE_POWER_OF) {
      return new Cell(toString());
    }

    printOperation();
    // The default PDF font lacks some Unicode superscripts. Raise ordinary digits instead.
    final var paragraph = new Paragraph(String.format("%d.) %s", index, firstOperand));
    final var font = new Font(Font.UNDEFINED, Font.DEFAULTSIZE * 2f / 3f);
    final var exponent = new Chunk(Integer.toString(secondOperand.intValue()), font);
    paragraph.add(exponent.setTextRise(Font.DEFAULTSIZE / 3f));
    paragraph.add(ANSWER_SPACE);
    return new Cell(paragraph);
  }
}
