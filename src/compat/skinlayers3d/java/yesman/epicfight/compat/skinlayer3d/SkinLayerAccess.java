package yesman.epicfight.compat.skinlayer3d;

import dev.tr7zw.skinlayers.versionless.render.CustomizableCube;
import dev.tr7zw.skinlayers.versionless.render.CustomModelPart;
import dev.tr7zw.skinlayers.versionless.util.Vector3;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;

/// Pengganti accessor mixin di versi NeoForge.
///
/// Field milik 3D Skin Layers bersifat protected, jadi dibaca lewat VarHandle (static final, sehingga
/// dioptimasi JIT dan tidak ada boxing). Nested class `CustomizableCube.Polygon`/`Vertex` ditandai
/// protected di atribut InnerClasses jar 1.11.4, sehingga javac menolak menyebut tipenya; bagian itu
/// dibaca lewat reflection dan dipetakan ke record kecil milik port ini.
public final class SkinLayerAccess {
    private static final VarHandle X, Y, Z, X_ROT, Y_ROT, Z_ROT;
    private static final Field POLYGONS, POLYGON_VERTICES, POLYGON_NORMAL, VERTEX_POS, VERTEX_U, VERTEX_V;

    /// Data poligon yang sudah dipetakan keluar dari tipe protected.
    public record PolygonData(float normalX, float normalY, float normalZ, VertexData[] vertices) {}

    /// Data vertex yang sudah dipetakan keluar dari tipe protected.
    public record VertexData(float x, float y, float z, float u, float v) {}

    static {
        try {
            MethodHandles.Lookup part = MethodHandles.privateLookupIn(CustomModelPart.class, MethodHandles.lookup());
            X = part.findVarHandle(CustomModelPart.class, "x", float.class);
            Y = part.findVarHandle(CustomModelPart.class, "y", float.class);
            Z = part.findVarHandle(CustomModelPart.class, "z", float.class);
            X_ROT = part.findVarHandle(CustomModelPart.class, "xRot", float.class);
            Y_ROT = part.findVarHandle(CustomModelPart.class, "yRot", float.class);
            Z_ROT = part.findVarHandle(CustomModelPart.class, "zRot", float.class);

            Class<?> polygonClass = Class.forName("dev.tr7zw.skinlayers.versionless.render.CustomizableCube$Polygon");
            Class<?> vertexClass = Class.forName("dev.tr7zw.skinlayers.versionless.render.CustomizableCube$Vertex");

            POLYGONS = field(CustomizableCube.class, "polygons");
            POLYGON_VERTICES = polygonClass.getField("vertices");
            POLYGON_NORMAL = polygonClass.getField("normal");
            VERTEX_POS = vertexClass.getField("pos");
            VERTEX_U = vertexClass.getField("u");
            VERTEX_V = vertexClass.getField("v");
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    public static float x(CustomModelPart part) { return (float) X.get(part); }
    public static float y(CustomModelPart part) { return (float) Y.get(part); }
    public static float z(CustomModelPart part) { return (float) Z.get(part); }
    public static float xRot(CustomModelPart part) { return (float) X_ROT.get(part); }
    public static float yRot(CustomModelPart part) { return (float) Y_ROT.get(part); }
    public static float zRot(CustomModelPart part) { return (float) Z_ROT.get(part); }

    /// Copies the cube's polygons into plain records. Only called while a player mesh is baked, never per frame.
    public static PolygonData[] polygons(CustomizableCube cube) {
        try {
            Object[] polygons = (Object[]) POLYGONS.get(cube);

            if (polygons == null) {
                return new PolygonData[0];
            }

            PolygonData[] result = new PolygonData[polygons.length];

            for (int i = 0; i < polygons.length; i++) {
                Object polygon = polygons[i];

                if (polygon == null) {
                    continue;
                }

                Object[] vertices = (Object[]) POLYGON_VERTICES.get(polygon);
                VertexData[] vertexData = new VertexData[vertices.length];

                for (int j = 0; j < vertices.length; j++) {
                    vertexData[j] = vertex(vertices[j]);
                }

                Vector3 normal = (Vector3) POLYGON_NORMAL.get(polygon);
                result[i] = new PolygonData(normal.x, normal.y, normal.z, vertexData);
            }

            return result;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("3D Skin Layers changed its cube layout", e);
        }
    }

    private static VertexData vertex(Object vertex) throws IllegalAccessException {
        Vector3 pos = (Vector3) VERTEX_POS.get(vertex);
        return new VertexData(pos.x, pos.y, pos.z, (float) VERTEX_U.get(vertex), (float) VERTEX_V.get(vertex));
    }

    private SkinLayerAccess() {}
}
