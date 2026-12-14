@extends('layouts.admin')

@section('title', 'User Details')
@section('page-title', 'User Details')

@section('content')
<div class="mb-4">
    <a href="{{ route('admin.users.index') }}" class="btn btn-outline-primary btn-sm">
        <i class="bi bi-arrow-left me-1"></i> Back to Users
    </a>
</div>

<div class="row g-4">
    <!-- User Info Card -->
    <div class="col-lg-4">
        <div class="card">
            <div class="card-body text-center py-4">
                <div class="user-avatar mx-auto mb-3" style="width: 80px; height: 80px; font-size: 32px;">
                    {{ substr($user->name, 0, 1) }}
                </div>
                <h4 class="mb-1">{{ $user->name }}</h4>
                <p class="text-muted mb-3">{{ $user->email }}</p>
                
                <div class="d-flex justify-content-center gap-4 mb-3">
                    <div class="text-center">
                        <h5 class="mb-0">{{ $user->orders->count() }}</h5>
                        <small class="text-muted">Orders</small>
                    </div>
                    <div class="text-center">
                        <h5 class="mb-0">Rp{{ number_format($user->orders->sum('total_price'), 0, ',', '.') }}</h5>
                        <small class="text-muted">Total Spent</small>
                    </div>
                </div>
                
                <hr>
                
                <div class="text-start">
                    <p class="mb-2"><strong>Phone:</strong> {{ $user->phone ?? 'Not provided' }}</p>
                    <p class="mb-2"><strong>Address:</strong> {{ $user->address ?? 'Not provided' }}</p>
                    <p class="mb-0"><strong>Joined:</strong> {{ $user->created_at->format('F d, Y') }}</p>
                </div>
            </div>
        </div>
        
        <!-- Actions Card -->
        <div class="card mt-4">
            <div class="card-header">Actions</div>
            <div class="card-body">
                <form action="{{ route('admin.users.destroy', $user) }}" method="POST" onsubmit="return confirm('Are you sure you want to delete this user? This action cannot be undone.')">
                    @csrf
                    @method('DELETE')
                    <button type="submit" class="btn btn-outline-danger w-100">
                        <i class="bi bi-trash me-2"></i> Delete User
                    </button>
                </form>
            </div>
        </div>
    </div>
    
    <!-- User Orders -->
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">
                <span>Order History</span>
                <span class="badge bg-primary rounded-pill">{{ $user->orders->count() }}</span>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Order ID</th>
                                <th>Items</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Date</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            @forelse($user->orders->sortByDesc('created_at') as $order)
                            <tr>
                                <td class="fw-medium">#{{ $order->id }}</td>
                                <td>{{ $order->items->count() }} item(s)</td>
                                <td>Rp{{ number_format($order->total_price, 0, ',', '.') }}</td>
                                <td>{!! $order->status_badge !!}</td>
                                <td>{{ $order->created_at->format('M d, Y') }}</td>
                                <td>
                                    <a href="{{ route('admin.orders.show', $order) }}" class="btn btn-sm btn-outline-primary">
                                        <i class="bi bi-eye"></i>
                                    </a>
                                </td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="6" class="text-center py-4 text-muted">No orders yet</td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
@endsection
