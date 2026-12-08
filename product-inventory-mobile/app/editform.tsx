
import { useEffect, useState } from 'react';
import {
  View,
  Text,
  TextInput,
  StyleSheet,
  Pressable,
  ScrollView,
} from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';

import {
  getProduct,
  updateProduct,
} from '@/services/productService';

export default function EditForm() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const router = useRouter();

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [price, setPrice] = useState('');
  const [stock, setStock] = useState('');

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Load the existing product
  useEffect(() => {
    async function loadProduct() {
      try {
        const product = await getProduct(Number(id));

        setName(product.name);
        setDescription(product.description ?? '');
        setPrice(String(product.price));
        setStock(String(product.stock));
      } catch (err) {
        setError(
          err instanceof Error ? err.message : 'Unable to load product.'
        );
      } finally {
        setLoading(false);
      }
    }

    void loadProduct();
  }, [id]);

  // Save the changes
  async function handleUpdate() {
    setError(null);

    if (!name.trim() || !price.trim() || !stock.trim()) {
      setError('Please fill in all required fields.');
      return;
    }

    if (
      !Number.isFinite(Number(price)) ||
      !Number.isInteger(Number(stock)) ||
      Number(price) < 0 ||
      Number(stock) < 0
    ) {
      setError('Please enter a valid price and stock quantity.');
      return;
    }

    try {
      setLoading(true);

      const existingProduct = await getProduct(Number(id));

      const updatedProduct = {
        name: name.trim(),
        description: description.trim() || null,
        price: Number(price),
        stock: Number(stock),
        categoryId: existingProduct.categoryId ?? 6,
      };

      await updateProduct(updatedProduct, Number(id));

      router.back();
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Unable to update product.'
      );
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return (
      <View style={styles.center}>
        <Text>Loading product...</Text>
      </View>
    );
  }

  return (
    <ScrollView contentContainerStyle={styles.container}>
      <Text style={styles.heading}>Edit Product</Text>

      <Text style={styles.label}>Product Name</Text>
      <TextInput
        style={styles.input}
        value={name}
        onChangeText={setName}
        placeholder="Product name"
      />

      <Text style={styles.label}>Description</Text>
      <TextInput
        style={[styles.input, styles.description]}
        value={description}
        onChangeText={setDescription}
        placeholder="Description"
        multiline
      />

      <Text style={styles.label}>Price</Text>
      <TextInput
        style={styles.input}
        value={price}
        onChangeText={setPrice}
        keyboardType="decimal-pad"
      />

      <Text style={styles.label}>Stock</Text>
      <TextInput
        style={styles.input}
        value={stock}
        onChangeText={setStock}
        keyboardType="number-pad"
      />

      {error && <Text style={styles.error}>{error}</Text>}

      <Pressable
        style={styles.button}
        onPress={handleUpdate}
        disabled={loading}
      >
        <Text style={styles.buttonText}>Save Changes</Text>
      </Pressable>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { padding: 20, paddingBottom: 40 },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  heading: {
    fontSize: 24,
    fontWeight: 'bold',
    marginBottom: 16,
    color: 'white',
  },
  label: {
    fontSize: 16,
    fontWeight: 'bold',
    marginTop: 12,
    color: 'white',
  },
  input: {
    borderWidth: 1,
    borderColor: '#888',
    borderRadius: 8,
    padding: 12,
    marginVertical: 8,
    fontSize: 16,
    color: 'white',
  },
  description: { minHeight: 90, textAlignVertical: 'top' },
  button: {
    backgroundColor: '#2563eb',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 20,
  },
  buttonText: { color: 'white', fontSize: 16, fontWeight: 'bold' },
  error: { color: '#ef4444', marginTop: 12 },
});
