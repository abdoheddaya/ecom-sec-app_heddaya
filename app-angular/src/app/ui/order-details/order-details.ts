import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ActivatedRoute} from '@angular/router';

@Component({
  selector: 'app-order-details',
  standalone: false,
  templateUrl: './order-details.html',
  styleUrl: './order-details.css',
})
export class OrderDetails implements OnInit {
  orderId!: string;
  orderDetails: any;

  constructor(private http: HttpClient,
              private route: ActivatedRoute,
              private cdr: ChangeDetectorRef) {
    this.orderId = route.snapshot.params['id'];
  }

  ngOnInit() {
    this.http.get("http://localhost:8088/api/orders/" + this.orderId).subscribe({
      next: data => {
        this.orderDetails = data;
        this.cdr.detectChanges();
      },
      error: err => console.log(err)
    });
  }

  getTotal(): number {
    let total = 0;
    for (const pi of this.orderDetails.productItems) {
      total += pi.price * pi.quantity;
    }
    return total;
  }
}
