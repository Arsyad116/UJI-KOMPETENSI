<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Product;
use App\Models\Category;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class ProductController extends Controller
{
    public function index(Request $request)
    {
        $query = Product::with('category');

        if ($request->has('search') && $request->search) {
            $search = $request->search;
            $query->where(function($q) use ($search) {
                $q->where('name', 'like', "%{$search}%")
                  ->orWhere('brand', 'like', "%{$search}%");
            });
        }

        if ($request->has('category') && $request->category) {
            $query->where('category_id', $request->category);
        }

        $products = $query->latest()->paginate(10);
        $categories = Category::all();

        return view('admin.products.index', compact('products', 'categories'));
    }

    public function create()
    {
        $categories = Category::all();
        return view('admin.products.create', compact('categories'));
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:200',
            'brand' => 'required|string|max:100',
            'price' => 'required|numeric|min:1000',
            'image_url' => 'required|url',
            'size' => 'required|string|max:20',
            'condition' => 'required|string|max:50',
            'description' => 'required|string',
            'category_id' => 'required|exists:categories,id',
            'year' => 'nullable|string|max:20',
            'stock' => 'required|integer|min:0',
        ]);

        $validated['is_verified'] = $request->has('is_verified');
        $validated['has_original_box'] = $request->has('has_original_box');
        $validated['is_featured'] = $request->has('is_featured');
        $validated['is_trending'] = $request->has('is_trending');

        Product::create($validated);

        return redirect()->route('admin.products.index')
            ->with('success', 'Product created successfully!');
    }

    public function edit(Product $product)
    {
        $categories = Category::all();
        return view('admin.products.edit', compact('product', 'categories'));
    }

    public function update(Request $request, Product $product)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:200',
            'brand' => 'required|string|max:100',
            'price' => 'required|numeric|min:1000',
            'image_url' => 'required|url',
            'size' => 'required|string|max:20',
            'condition' => 'required|string|max:50',
            'description' => 'required|string',
            'category_id' => 'required|exists:categories,id',
            'year' => 'nullable|string|max:20',
            'stock' => 'required|integer|min:0',
        ]);

        $validated['is_verified'] = $request->has('is_verified');
        $validated['has_original_box'] = $request->has('has_original_box');
        $validated['is_featured'] = $request->has('is_featured');
        $validated['is_trending'] = $request->has('is_trending');

        $product->update($validated);

        return redirect()->route('admin.products.index')
            ->with('success', 'Product updated successfully!');
    }

    public function destroy(Product $product)
    {
        $product->delete();

        return redirect()->route('admin.products.index')
            ->with('success', 'Product deleted successfully!');
    }
}
