@extends('layouts.admin')

@section('title', 'Order Details')
@section('page-title', 'Order ' . $order->order_number)

@section('content')
<div class="row g-4">
    <div class="col-lg-8">
        <!-- Order Items -->
        <div class="card mb-4">
            <div class="card-header">
                Order Items
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead>
                            <tr>
                                <th class="ps-4">Product</th>
                                <th>Price</th>
                                <th>Qty</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <tbody>
                            @foreach($order->items as $item)
                            <tr>
                                <td class="ps-4">
                                    <div class="d-flex align-items-center gap-3">
                                        <img src="{{ $item->product_image }}" class="product-img" alt="{{ $item->product_name }}">
                                        <div>
                                            <div class="fw-medium">{{ $item->product_name }}</div>
                                            <small class="text-muted">ID: {{ $item->product_id }}</small>
                                        </div>
                                    </div>
                                </td>
                                <td>Rp{{ number_format($item->price, 0, ',', '.') }}</td>
                                <td>
                                    {{ $item->quantity }}
                                    {{ $item->unit === 'dozen' ? 'lusinan (12 pcs)' : 'pcs' }}
                                </td>
                                <td>Rp{{ number_format($item->price * $item->quantity, 0, ',', '.') }}</td>
                            </tr>
                            @endforeach
                        </tbody>
                        <tfoot class="table-light">
                            <tr>
                                <td colspan="3" class="text-end pe-4"><strong>Subtotal</strong></td>
                                <td>Rp{{ number_format($order->subtotal, 0, ',', '.') }}</td>
                            </tr>
                            <tr>
                                <td colspan="3" class="text-end pe-4">Shipping</td>
                                <td>Rp{{ number_format($order->shipping, 0, ',', '.') }}</td>
                            </tr>
                            <tr>
                                <td colspan="3" class="text-end pe-4">Tax</td>
                                <td>Rp{{ number_format($order->tax, 0, ',', '.') }}</td>
                            </tr>
                            <tr>
                                <td colspan="3" class="text-end pe-4"><strong>Total</strong></td>
                                <td><strong>Rp{{ number_format($order->total, 0, ',', '.') }}</strong></td>
                            </tr>
                        </tfoot>
                    </table>
                </div>
            </div>
        </div>
        
        <!-- Shipping Info -->
        <div class="card">
            <div class="card-header">Shipping Information</div>
            <div class="card-body">
                <div class="row">
                    <div class="col-md-6">
                        <p class="mb-1 text-muted">Shipping Name</p>
                        <p class="fw-medium mb-0" style="color: #f3f6ff;">{{ $order->shipping_name ?? 'N/A' }}</p>
                    </div>
                    <div class="col-md-6">
                        <p class="mb-1 text-muted">Payment Method</p>
                        <p class="fw-medium mb-0" style="color: #f3f6ff;">{{ ucfirst($order->payment_method ?? 'Card') }}</p>
                    </div>
                </div>
                <div class="row mt-3">
                    <div class="col-md-6">
                        <p class="mb-1 text-muted">Address</p>
                        <p class="fw-medium mb-0" style="color: #f3f6ff;">{{ $order->shipping_address ?? 'N/A' }}</p>
                    </div>
                    <div class="col-md-6">
                        <p class="mb-1 text-muted">City & ZIP</p>
                        <p class="fw-medium mb-0" style="color: #f3f6ff;">{{ $order->shipping_city ?? '' }} {{ $order->shipping_zip ?? '' }}</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <div class="col-lg-4">
        <!-- Order Status -->
        <div class="card mb-4">
            <div class="card-header">Order Status</div>
            <div class="card-body">
                <div class="mb-3">
                    <span class="badge bg-{{ $order->status_badge }} fs-6">
                        {{ ucfirst($order->status) }}
                    </span>
                </div>
                
                <form action="{{ route('admin.orders.updateStatus', $order) }}" method="POST">
                    @csrf
                    @method('PATCH')
                    
                    <div class="mb-3">
                        <label class="form-label">Update Status</label>
                        <select name="status" class="form-select">
                            <option value="processing" {{ $order->status == 'processing' ? 'selected' : '' }}>Processing</option>
                            <option value="shipped" {{ $order->status == 'shipped' ? 'selected' : '' }}>Shipped</option>
                            <option value="completed" {{ $order->status == 'completed' ? 'selected' : '' }}>Completed</option>
                            <option value="cancelled" {{ $order->status == 'cancelled' ? 'selected' : '' }}>Cancelled</option>
                        </select>
                    </div>
                    
                    <button type="submit" class="btn btn-primary w-100">Update Status</button>
                </form>
            </div>
        </div>
        
        <!-- Customer Info -->
        <div class="card">
            <div class="card-header">Customer</div>
            <div class="card-body">
                @if($order->user)
                    <div class="d-flex align-items-center gap-3 mb-3">
                        <div class="user-avatar">
                            {{ substr($order->user->name, 0, 1) }}
                        </div>
                        <div>
                            <div class="fw-medium">{{ $order->user->name }}</div>
                            <small class="text-muted">{{ $order->user->email }}</small>
                        </div>
                    </div>
                    <a href="{{ route('admin.users.show', $order->user) }}" class="btn btn-outline-primary btn-sm w-100">
                        View Customer
                    </a>
                @else
                    <p class="text-muted mb-0">Guest Order</p>
                @endif
            </div>
        </div>
    </div>
</div>

<div class="mt-4">
    <a href="{{ route('admin.orders.index') }}" class="btn btn-outline-secondary">
        <i class="bi bi-arrow-left me-1"></i>Back to Orders
    </a>
</div>
@endsection
