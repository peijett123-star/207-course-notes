/** A rectangle with dimensions that can be scaled. */
public class Rectangle {

  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the width of the rectangle
   * @param height the height of the rectangle
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Calculates the rectangle's area.
   *
   * @return the product of the width and height
   */
  public double area() {
    return width * height;
  }

  /**
   * Multiplies both dimensions by the given factor.
   *
   * @param factor the scale factor for both dimensions
   */
  public void scale(double factor) {
    width *= factor;
    height *= factor;
  }

  /**
   * Compares this rectangle's area with another rectangle's area.
   *
   * @param other the rectangle to compare with
   * @return true if this rectangle has a greater area
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
