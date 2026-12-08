
import { useCallback, useState } from 'react';
import {
  ActivityIndicator,
  FlatList,
  Pressable,
  StyleSheet,
} from 'react-native';
import { useRouter, useFocusEffect } from 'expo-router';

import Colors from '@/constants/Colors';
import { Text, View } from '@/components/Themed';
import { useColorScheme } from '@/components/useColorScheme';
import {
  getProducts,
  type Product,
  deleteProduct,
} from '@/services/productService';

export default function ProductListScreen() {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const colorScheme = useColorScheme();
  const router = useRouter();

  useFocusEffect(
    useCallback(() => {
      let isActive = true;

      async function loadProducts() {
        setLoading(true);
        setError(null);

        try {
          const result = await getProducts();

          if (isActive) {
            setProducts(result);
          }
        } catch (requestError) {
          if (isActive) {
            setError(
              requestError instanceof Error
                ? requestError.message
                : 'Unable to load products.'
            );
          }
        } finally {
          if (isActive) {
            setLoading(false);
          }
        }
      }

      void loadProducts();

      return () => {
        isActive = false;
      };
    }, [])
  );

  if (loading) {
    return (
      <View style={styles.centered}>
        <ActivityIndicator color={Colors[colorScheme].tint} />
        <Text style={styles.message}>Loading products...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.centered}>
        <Text style={styles.errorTitle}>Could not load products</Text>
        <Text style={styles.message}>{error}</Text>
      </View>
    );
  }

  return (
    <View style={{ flex: 1 }}>
      <Pressable
        style={{
          backgroundColor: Colors[colorScheme].tint,
          padding: 16,
          margin: 16,
          borderRadius: 10,
          alignItems: 'center',
        }}
        onPress={() => router.push('/creatform')}
      >
        <Text style={{ color: 'black', fontWeight: '600', fontSize: 16 }}>
          + Create Product
        </Text>
      </Pressable>

      <FlatList
        data={products}
        keyExtractor={(product) => String(product.id)}
        contentContainerStyle={styles.list}
        ListEmptyComponent={
          <Text style={styles.message}>No products found.</Text>
        }
        ItemSeparatorComponent={() => <View style={styles.separator} />}
        renderItem={({ item }: { item: Product }) => (
          <View style={styles.card} lightColor="#f4f6f8" darkColor="#1c1c1e">
            <Text style={styles.productName}>{item.name}</Text>
            <Text style={styles.detail}>
              Price: {item.price.toFixed(2)}
            </Text>
            <Text style={styles.detail}>Stock: {item.stock}</Text>
            <Text style={styles.detail}>
              Category: {item.categoryName || 'Uncategorized'}
            </Text>

            <Pressable
              onPress={() =>
                router.push({
                  pathname: '/editform',
                  params: { id: item.id.toString() },
                })
              }
              style={{
                marginTop: 10,
                backgroundColor: Colors[colorScheme].tint,
                paddingVertical: 8,
                paddingHorizontal: 16,
                borderRadius: 5,
                alignItems: 'center',
              }}
            >
              <Text style={{ color: 'black', fontWeight: '600', fontSize: 16 }}>
                Edit
              </Text>
            </Pressable>

            <Pressable
              onPress={async () => {
                try {
                  await deleteProduct(item.id);

                  setProducts((currentProducts) =>
                    currentProducts.filter((p) => p.id !== item.id)
                  );
                } catch (error) {
                  setError(
                    error instanceof Error
                      ? error.message
                      : 'Unable to delete product.'
                  );
                }
              }}
              style={{
                marginTop: 10,
                backgroundColor: 'red',
                paddingVertical: 8,
                paddingHorizontal: 16,
                borderRadius: 5,
                alignItems: 'center',
              }}
            >
              <Text style={{ color: 'white' }}>Delete</Text>
            </Pressable>
          </View>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  centered: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 24,
  },
  message: {
    marginTop: 10,
    fontSize: 16,
    textAlign: 'center',
  },
  errorTitle: {
    fontSize: 18,
    fontWeight: '600',
    textAlign: 'center',
  },
  list: {
    padding: 16,
    flexGrow: 1,
  },
  separator: {
    height: 12,
  },
  card: {
    borderRadius: 10,
    padding: 16,
  },
  productName: {
    fontSize: 18,
    fontWeight: '600',
    marginBottom: 8,
  },
  detail: {
    fontSize: 15,
    marginTop: 4,
  },
});