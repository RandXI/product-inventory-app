export interface Product {
  id: number;
  name: string;
  price: number;
  stock: number;
  description: string | null;
  categoryId: number | null;
  categoryName: string | null;
}

export interface ProductRequest {
  name: string;
  description: string | null;
  price: number;
  stock: number;
  categoryId: number;
}

interface ProductPage {
  content: Product[];
}

function isProductPage(value: unknown): value is ProductPage {
  return (
    typeof value === 'object' &&
    value !== null &&
    'content' in value &&
    Array.isArray(value.content)
  );
}

// Get all products
export async function getProducts(): Promise<Product[]> {
  const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');
  console.log('API URL:', apiBaseUrl);

  if (!apiBaseUrl) {
    throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
  }

  const response = await fetch(`${apiBaseUrl}/products`);

  if (!response.ok) {
    throw new Error(`Could not load products (HTTP ${response.status}).`);
  }

  const page: unknown = await response.json();

  if (!isProductPage(page)) {
    throw new Error('The products API returned an unexpected response.');
  }

  return page.content;
}

// Get one product by ID
export async function getProduct(id: number): Promise<Product> {
  const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');

  if (!apiBaseUrl) {
    throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
  }

  const response = await fetch(`${apiBaseUrl}/products/${id}`);

  if (!response.ok) {
    throw new Error(`Could not load product (HTTP ${response.status}).`);
  }

  const product: Product = await response.json();

  return product;
}

// Create a product
export async function createProduct(
  product: ProductRequest
): Promise<Product> {
  const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');

  if (!apiBaseUrl) {
    throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
  }

  const response = await fetch(`${apiBaseUrl}/products`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(product),
  });

  if (!response.ok) {
    throw new Error(`Could not create product (HTTP ${response.status}).`);
  }

  const createdProduct: Product = await response.json();

  return createdProduct;
}

// Update an existing product
export async function updateProduct(
  product: ProductRequest,
  id: number
): Promise<Product> {
  const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');

  if (!apiBaseUrl) {
    throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
  }

  const response = await fetch(`${apiBaseUrl}/products/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(product),
  });

  if (!response.ok) {
    throw new Error(`Could not update product (HTTP ${response.status}).`);
  }

  const updatedProduct: Product = await response.json();

  return updatedProduct;
}

//Delete the products
export async function deleteProduct(id: number): Promise<void> {
  const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');
  if(!apiBaseUrl){
    throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
  }
  const response = await fetch(`${apiBaseUrl}/products/${id}`, {
    method: 'DELETE',
  });

  if (!response.ok) {
    throw new Error(`Could not delete product (HTTP ${response.status}).`);
  }
  console.log(`Product with ID ${id} deleted successfully.`);
  return;
}