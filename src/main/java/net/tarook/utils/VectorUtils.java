package net.tarook.utils;

import org.joml.Vector3d;

public class VectorUtils {
    public static boolean isDirectionWithinAngle(Vector3d direction, Vector3d targetDirection, double angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        double dotProduct = direction.normalize().dot(targetDirection.normalize());
        double angleBetween = Math.acos(dotProduct);
        return angleBetween <= angleRadians;
    }

    public static boolean isDirectionWithinThreshold(Vector3d direction, Vector3d targetDirection, double threshold) {
        double dotProduct = direction.normalize().dot(targetDirection.normalize());
        return dotProduct >= threshold;
    }

    public static Vector3d projectOntoPlane(Vector3d vector, Vector3d planeNormal) {
        double dotProduct = vector.dot(planeNormal);
        return new Vector3d(vector).sub(new Vector3d(planeNormal).mul(dotProduct));
    }
}
