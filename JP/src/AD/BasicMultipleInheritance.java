package AD;

		interface Animals{
			void sound();
		}
	class Dog implements Animal{
		@Override
		public void sound() {
			System.out.println("Dog Boww");
		}
	}
	
	class Cat implements Animal{
		@Override 
		public void sound() {
			System.out.println("Cat Meow");
		}
	}

public class BasicMultipleInheritance {	
public static void main(String[] args) {
	Dog d1 = new Dog();
	d1.sound();
	Cat c1 = new Cat();
	c1.sound();
}
}
