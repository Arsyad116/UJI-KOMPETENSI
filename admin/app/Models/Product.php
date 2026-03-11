<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Product extends Model
{
    public $timestamps = false;

    protected $fillable = [
        'name',
        'brand',
        'price',
        'image_url',
        'size',
        'condition',
        'description',
        'is_verified',
        'year',
        'has_original_box',
        'category_id',
        'stock',
        'is_featured',
        'is_trending',
    ];

    protected $casts = [
        'price' => 'decimal:2',
        'is_verified' => 'boolean',
        'has_original_box' => 'boolean',
        'is_featured' => 'boolean',
        'is_trending' => 'boolean',
    ];

    public function category()
    {
        return $this->belongsTo(Category::class);
    }

    public function orderItems()
    {
        return $this->hasMany(OrderItem::class);
    }
}
