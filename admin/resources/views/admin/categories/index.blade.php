@extends('layouts.admin')

@section('title', 'Categories')
@section('page-title', 'Categories')

@section('content')
<div class="row g-4">
    <!-- Add Category Form -->
    <div class="col-lg-4">
        <div class="card">
            <div class="card-header">
                <span id="form-title">Add New Category</span>
            </div>
            <div class="card-body">
                <form id="category-form" action="{{ route('admin.categories.store') }}" method="POST">
                    @csrf
                    <div id="method-field"></div>
                    
                    <div class="mb-3">
                        <label class="form-label">Category Name <span class="text-danger">*</span></label>
                        <input type="text" name="name" id="category-name" class="form-control @error('name') is-invalid @enderror" value="{{ old('name') }}" required>
                        @error('name')
                        <div class="invalid-feedback">{{ $message }}</div>
                        @enderror
                    </div>
                    
                    <div class="mb-3">
                        <label class="form-label">Icon URL</label>
                        <input type="url" name="icon_url" id="category-icon" class="form-control @error('icon_url') is-invalid @enderror" value="{{ old('icon_url') }}" placeholder="https://example.com/icon.png">
                        @error('icon_url')
                        <div class="invalid-feedback">{{ $message }}</div>
                        @enderror
                        <div class="form-text">Optional icon image URL for the category</div>
                    </div>
                    
                    <div class="d-grid gap-2">
                        <button type="submit" id="submit-btn" class="btn btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Add Category
                        </button>
                        <button type="button" id="cancel-btn" class="btn btn-outline-secondary d-none" onclick="resetForm()">
                            Cancel Edit
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    
    <!-- Categories List -->
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">
                <span>All Categories</span>
                <span class="badge bg-primary rounded-pill">{{ $categories->count() }}</span>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Icon</th>
                                <th>Name</th>
                                <th>Products</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            @forelse($categories as $category)
                            <tr>
                                <td style="width: 60px;">
                                    @if($category->icon_url)
                                    <img src="{{ $category->icon_url }}" alt="{{ $category->name }}" style="width: 40px; height: 40px; object-fit: contain;">
                                    @else
                                    <div class="d-flex align-items-center justify-content-center bg-light rounded" style="width: 40px; height: 40px;">
                                        <i class="bi bi-folder text-muted"></i>
                                    </div>
                                    @endif
                                </td>
                                <td class="fw-medium">{{ $category->name }}</td>
                                <td>
                                    <span class="badge bg-secondary">{{ $category->products_count ?? $category->products->count() }} products</span>
                                </td>
                                <td>
                                    <div class="btn-group btn-group-sm">
                                        <button type="button" class="btn btn-outline-primary" onclick="editCategory({{ $category->id }}, '{{ addslashes($category->name) }}', '{{ $category->icon_url }}')">
                                            <i class="bi bi-pencil"></i>
                                        </button>
                                        <form action="{{ route('admin.categories.destroy', $category) }}" method="POST" onsubmit="return confirm('Delete this category? Products will become uncategorized.')">
                                            @csrf
                                            @method('DELETE')
                                            <button type="submit" class="btn btn-outline-danger" {{ $category->products->count() > 0 ? 'title=Has products' : '' }}>
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="4" class="text-center py-4 text-muted">No categories yet</td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="card mt-4">
    <div class="card-header d-flex justify-content-between align-items-center">
        <span>Edit Product Categories</span>
        <span class="badge bg-primary rounded-pill">{{ $products->total() }} products</span>
    </div>
    <div class="card-body">
        <p class="text-muted">Choose an existing category for each product, then save your change.</p>
        @error('category_id')
            <div class="alert alert-danger" role="alert">{{ $message }}</div>
        @enderror

        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                    <tr>
                        <th>Product</th>
                        <th>Current Category</th>
                        <th>New Category</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    @forelse($products as $product)
                    <tr>
                        <td>
                            <div class="fw-medium">{{ $product->name }}</div>
                            <small class="text-muted">{{ $product->brand }}</small>
                        </td>
                        <td>{{ $product->category->name ?? 'No Category' }}</td>
                        <td colspan="2">
                            <form action="{{ route('admin.categories.products.update', $product) }}" method="POST" class="d-flex gap-2">
                                @csrf
                                @method('PATCH')
                                <input type="hidden" name="page" value="{{ $products->currentPage() }}">
                                <select name="category_id" class="form-select" aria-label="Category for {{ $product->name }}" required>
                                    <option value="">Select category</option>
                                    @foreach($categories as $category)
                                        <option value="{{ $category->id }}" {{ $product->category_id == $category->id ? 'selected' : '' }}>
                                            {{ $category->name }}
                                        </option>
                                    @endforeach
                                </select>
                                <button type="submit" class="btn btn-outline-primary text-nowrap">
                                    <i class="bi bi-check-lg me-1"></i>Save
                                </button>
                            </form>
                        </td>
                    </tr>
                    @empty
                    <tr>
                        <td colspan="4" class="text-center py-4 text-muted">No products available</td>
                    </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        <div class="d-flex justify-content-center mt-3">
            {{ $products->links() }}
        </div>
    </div>
</div>

<script>
const categoryUpdateUrl = @json(route('admin.categories.update', ['category' => '__CATEGORY_ID__']));

function editCategory(id, name, iconUrl) {
    document.getElementById('form-title').textContent = 'Edit Category';
    document.getElementById('category-name').value = name;
    document.getElementById('category-icon').value = iconUrl || '';
    document.getElementById('submit-btn').innerHTML = '<i class="bi bi-check-lg me-1"></i> Update Category';
    document.getElementById('cancel-btn').classList.remove('d-none');
    
    // Update form action and method
    const form = document.getElementById('category-form');
    form.action = categoryUpdateUrl.replace('__CATEGORY_ID__', id);
    document.getElementById('method-field').innerHTML = '@method("PUT")';
}

function resetForm() {
    document.getElementById('form-title').textContent = 'Add New Category';
    document.getElementById('category-name').value = '';
    document.getElementById('category-icon').value = '';
    document.getElementById('submit-btn').innerHTML = '<i class="bi bi-plus-lg me-1"></i> Add Category';
    document.getElementById('cancel-btn').classList.add('d-none');
    
    // Reset form action and method
    const form = document.getElementById('category-form');
    form.action = '{{ route("admin.categories.store") }}';
    document.getElementById('method-field').innerHTML = '';
}
</script>
@endsection
