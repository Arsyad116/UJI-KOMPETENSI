@extends('layouts.admin')

@section('title', 'Dashboard')
@section('page-title', 'Dashboard')

@section('content')
<!-- Stats Cards -->
<div class="row g-4 mb-4">
    <div class="col-md-6 col-xl-3">
        <div class="stat-card fade-in" style="animation-delay: 0.1s;">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-value">{{ $stats['total_products'] }}</div>
                    <div class="stat-label">Total Products</div>
                </div>
                <div class="stat-icon purple">
                    <i class="bi bi-box-seam"></i>
                </div>
            </div>
        </div>
    </div>
    
    <div class="col-md-6 col-xl-3">
        <div class="stat-card fade-in" style="animation-delay: 0.2s;">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-value">{{ $stats['total_orders'] }}</div>
                    <div class="stat-label">Total Orders</div>
                </div>
                <div class="stat-icon cyan">
                    <i class="bi bi-bag-check"></i>
                </div>
            </div>
        </div>
    </div>
    
    <div class="col-md-6 col-xl-3">
        <div class="stat-card fade-in" style="animation-delay: 0.3s;">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="stat-value">{{ $stats['total_users'] }}</div>
                    <div class="stat-label">Total Users</div>
                </div>
                <div class="stat-icon green">
                    <i class="bi bi-people"></i>
                </div>
            </div>
        </div>
    </div>
    
    <div class="col-md-6 col-xl-3">
        <div class="stat-card fade-in" style="animation-delay: 0.4s;">
            <div class="d-flex justify-content-between align-items-start">
                <div class="revenue-stat-content">
                    <div class="stat-value revenue-value">Rp{{ number_format($stats['total_revenue'], 0, ',', '.') }}</div>
                    <div class="stat-label">Total Revenue</div>
                </div>
                <div class="stat-icon orange">
                    <i class="bi bi-cash-stack"></i>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="row g-4">
    <!-- Recent Orders -->
    <div class="col-lg-8">
        <div class="card fade-in" style="animation-delay: 0.5s;">
            <div class="card-header">
                <span><i class="bi bi-clock-history me-2"></i>Recent Orders</span>
                <a href="{{ route('admin.orders.index') }}" class="btn btn-sm btn-outline-primary">
                    View All <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table mb-0">
                        <thead>
                            <tr>
                                <th class="ps-4">Order ID</th>
                                <th>Customer</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Date</th>
                            </tr>
                        </thead>
                        <tbody>
                            @forelse($recentOrders as $order)
                            <tr>
                                <td class="ps-4">
                                    <a href="{{ route('admin.orders.show', $order) }}" class="fw-medium">
                                        {{ $order->order_number }}
                                    </a>
                                </td>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <div class="user-avatar" style="width: 32px; height: 32px; font-size: 0.75rem;">
                                            {{ substr($order->shipping_name ?? ($order->user->name ?? 'G'), 0, 1) }}
                                        </div>
                                        <span>{{ $order->shipping_name ?? ($order->user->name ?? 'Guest') }}</span>
                                    </div>
                                </td>
                                <td class="fw-medium">Rp{{ number_format($order->total, 0, ',', '.') }}</td>
                                <td>
                                    <span class="badge bg-{{ $order->status_badge }}">
                                        <i class="bi bi-circle-fill me-1" style="font-size: 0.5rem;"></i>
                                        {{ ucfirst($order->status) }}
                                    </span>
                                </td>
                                <td class="text-muted">{{ $order->created_at->format('M d, Y') }}</td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="5" class="text-center py-5">
                                    <i class="bi bi-inbox text-muted" style="font-size: 2rem;"></i>
                                    <p class="text-muted mt-2 mb-0">No orders yet</p>
                                </td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
    
    <!-- Quick Stats & Top Products -->
    <div class="col-lg-4">
        <div class="card fade-in mb-4" style="animation-delay: 0.6s;">
            <div class="card-header">
                <span><i class="bi bi-graph-up me-2"></i>Quick Stats</span>
            </div>
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center mb-3 pb-3" style="border-bottom: 1px solid var(--border-color);">
                    <div class="d-flex align-items-center gap-2">
                        <div class="stat-icon orange" style="width: 36px; height: 36px; font-size: 0.9rem;">
                            <i class="bi bi-hourglass-split"></i>
                        </div>
                        <span style="color: var(--text-secondary);">Pending Orders</span>
                    </div>
                    <span class="badge bg-warning">{{ $stats['pending_orders'] }}</span>
                </div>
                
                <h6 class="mb-3" style="color: var(--text-primary);">
                    <i class="bi bi-trophy me-2"></i>Top Products
                </h6>
                @forelse($topProducts as $index => $product)
                <div class="d-flex align-items-center gap-3 mb-3 p-2 rounded" style="background: var(--bg-input);">
                    <span class="badge bg-secondary" style="min-width: 24px;">{{ $index + 1 }}</span>
                    <img src="{{ $product->image_url }}" class="product-img" alt="{{ $product->name }}" onerror="this.src='https://via.placeholder.com/50'">
                    <div class="flex-grow-1 overflow-hidden">
                        <div class="fw-medium text-truncate" style="max-width: 120px; color: var(--text-primary);">{{ $product->name }}</div>
                        <small style="color: var(--text-muted);">{{ $product->order_items_count }} orders</small>
                    </div>
                </div>
                @empty
                <div class="text-center py-3">
                    <i class="bi bi-box text-muted" style="font-size: 1.5rem;"></i>
                    <p class="text-muted mt-2 mb-0 small">No products yet</p>
                </div>
                @endforelse
            </div>
        </div>
    </div>
</div>
@endsection
